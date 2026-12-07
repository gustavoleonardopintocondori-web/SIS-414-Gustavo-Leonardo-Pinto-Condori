package bo.edu.vsiaf;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.LinkedHashMap;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class CrudIntegrationTest {
 @Autowired MockMvc mvc;
 @Autowired ObjectMapper mapper;

 private String token() throws Exception {
  var result=mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
   .content(mapper.writeValueAsString(Map.of("usuario","admin","password","admin"))))
   .andExpect(status().isOk()).andReturn();
  return mapper.readTree(result.getResponse().getContentAsString()).path("token").asText();
 }
 private JsonNode create(String resource,Map<String,Object> data,String token) throws Exception {
  var result=mvc.perform(post("/api/"+resource).header("Authorization","Bearer "+token)
   .contentType(MediaType.APPLICATION_JSON).content(mapper.writeValueAsString(data)))
   .andExpect(status().isCreated()).andReturn();
  return mapper.readTree(result.getResponse().getContentAsString());
 }
 private void crud(String resource,Map<String,Object> data,String field,Object edited,String token) throws Exception {
  JsonNode created=create(resource,data,token);
  String id=created.path("id").asText();
  assertFalse(id.isBlank());
  String path="/api/"+resource+"/"+id;
  mvc.perform(get(path)).andExpect(status().isOk()).andExpect(jsonPath("$."+field).value(data.get(field)));
  Map<String,Object> change=new LinkedHashMap<>(data);change.put(field,edited);
  mvc.perform(put(path).header("Authorization","Bearer "+token).contentType(MediaType.APPLICATION_JSON)
    .content(mapper.writeValueAsString(change))).andExpect(status().isOk()).andExpect(jsonPath("$."+field).value(edited));
  mvc.perform(get(path)).andExpect(status().isOk()).andExpect(jsonPath("$."+field).value(edited));
  mvc.perform(get("/api/"+resource)).andExpect(status().isOk());
  mvc.perform(delete(path).header("Authorization","Bearer "+token)).andExpect(status().isNoContent());
  mvc.perform(get(path)).andExpect(status().isNotFound());
 }

 @Test void altaConsultaModificacionYBajaEnModulos() throws Exception {
  String t=token();
  assertFalse(t.isBlank());
  crud("activos-fijos",Map.of("codigo","QA01","descripcion","Activo QA","valorAdquisicion",123,"grupoId",1),"descripcion","Activo editado",t);
  crud("grupos-contables",Map.of("codigo","QA02","descripcion","Grupo QA","vidaUtil",5,"depreciar",true),"descripcion","Grupo editado",t);
  crud("auxiliares",Map.of("codigo","QA03","descripcion","Auxiliar QA"),"descripcion","Auxiliar editado",t);
  crud("oficinas",Map.of("codigo","QA04","nombre","Oficina QA","estado","ACTIVO"),"estado","INACTIVO",t);
  crud("responsables",Map.of("codigo","QA05","nombre","Responsable QA","cargo","Prueba"),"cargo","Cargo editado",t);
  crud("unidades-admin",Map.of("ENTIDAD","QA01","UNIDAD","QA001","DESCRIP","Unidad QA","CIUDAD","La Paz","ESTADOUNI",1),"DESCRIP","Unidad editada",t);
  crud("usuarios",Map.of("usuario","qa","completo","Usuario QA"),"completo","Usuario editado",t);
  crud("reportes",Map.of("reportName","Reporte QA","modType","activos"),"reportName","Reporte editado",t);
 }
 @Test void evitaBorrarGrupoConAuxiliarYRequiereSesion() throws Exception {
  String t=token();
  var group=create("grupos-contables",Map.of("codigo","QAREF","descripcion","Grupo vinculado"),t);
  String groupId=group.path("id").asText();
  var auxiliary=create("auxiliares",Map.of("codigo","QAREF","descripcion","Auxiliar vinculado","grupoId",Long.parseLong(groupId)),t);
  String path="/api/grupos-contables/"+groupId;
  mvc.perform(delete(path)).andExpect(status().isUnauthorized());
  mvc.perform(delete(path).header("Authorization","Bearer "+t)).andExpect(status().isConflict());
  mvc.perform(delete("/api/auxiliares/"+auxiliary.path("id").asText()).header("Authorization","Bearer "+t)).andExpect(status().isNoContent());
  mvc.perform(delete(path).header("Authorization","Bearer "+t)).andExpect(status().isNoContent());
 }
 @Test void conservaCamposFichaActivos() throws Exception {
  String t=token();
  var data=new LinkedHashMap<String,Object>();
  data.put("codigo","QA-FICHA");data.put("descripcion","Ficha QA");
  data.put("valorAdquisicion",100);data.put("depreciar",true);data.put("actualizar",false);data.put("aprobado",false);
  var row=create("activos-fijos",data,t);String path="/api/activos-fijos/"+row.path("id").asText();
  mvc.perform(get(path)).andExpect(status().isOk()).andExpect(jsonPath("$.depreciar").value(true)).andExpect(jsonPath("$.actualizar").value(false));
  data.put("aprobado",true);data.put("descripcion","Ficha actualizada");
  mvc.perform(put(path).header("Authorization","Bearer "+t).contentType(MediaType.APPLICATION_JSON).content(mapper.writeValueAsString(data))).andExpect(status().isOk()).andExpect(jsonPath("$.aprobado").value(true)).andExpect(jsonPath("$.descripcion").value("Ficha actualizada"));
  mvc.perform(delete(path).header("Authorization","Bearer "+t)).andExpect(status().isNoContent());
 }
}
