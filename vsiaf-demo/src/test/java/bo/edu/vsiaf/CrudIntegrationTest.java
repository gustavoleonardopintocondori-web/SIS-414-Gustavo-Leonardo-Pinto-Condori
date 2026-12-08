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
  crud("auxiliares",Map.of("descripcion","Auxiliar QA","grupoId",1),"descripcion","Auxiliar editado",t);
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
 @Test void reporteYTransferenciaActualizanFicha() throws Exception {
  String t=token();
  var unit=create("unidades-admin",Map.of("ENTIDAD","QAT","UNIDAD","QT001","DESCRIP","Unidad destino","CIUDAD","La Paz","ESTADOUNI",1),t);
  var data=Map.<String,Object>of("codigo","QA-TR","descripcion","Activo traslado","fechaAdquisicion","2026-01-01","unidadId","ORIG");
  var asset=create("activos-fijos",data,t);String id=asset.path("id").asText();
  mvc.perform(get("/api/reportes/activos").param("activoId",id).param("desde","2026")).andExpect(status().isOk()).andExpect(jsonPath("$[0].codigo").value("QA-TR"));
  mvc.perform(post("/api/activos-fijos/"+id+"/transferir").header("Authorization","Bearer "+t).contentType(MediaType.APPLICATION_JSON).content("{\"unidadDestino\":\"QT001\",\"fecha\":\"2026-12-08\"}")).andExpect(status().isOk()).andExpect(jsonPath("$.unidadId").value("QT001"));
  mvc.perform(get("/api/reportes/activos").param("activoId",id).param("unidadId","QT001")).andExpect(status().isOk()).andExpect(jsonPath("$[0].id").value(Integer.parseInt(id)));
  mvc.perform(post("/api/activos-fijos").header("Authorization","Bearer "+t).contentType(MediaType.APPLICATION_JSON).content("{\"codigo\":\"QA-ERROR\",\"descripcion\":\"\"}")).andExpect(status().isBadRequest()).andExpect(jsonPath("$.mensaje").value("El activo debe tener necesariamente una descripción."));
  var movements=mapper.readTree(mvc.perform(get("/api/transferencias")).andReturn().getResponse().getContentAsString());
  for(var m:movements)if(m.path("activoId").asText().equals(id))mvc.perform(delete("/api/transferencias/"+m.path("id").asText()).header("Authorization","Bearer "+t)).andExpect(status().isNoContent());
  mvc.perform(delete("/api/activos-fijos/"+id).header("Authorization","Bearer "+t)).andExpect(status().isNoContent());
  mvc.perform(delete("/api/unidades-admin/"+unit.path("id").asText()).header("Authorization","Bearer "+t)).andExpect(status().isNoContent());
 }
 @Test void catalogoObservadoYValidaciones() throws Exception {
  String t=token();
  mvc.perform(get("/api/grupos-contables/8")).andExpect(status().isOk()).andExpect(jsonPath("$.descripcion").value("VEHÍCULOS AUTOMOTORES")).andExpect(jsonPath("$.vidaUtil").value(5));
  var data=new LinkedHashMap<String,Object>();data.put("codigo","QA-CAT");data.put("descripcion","Vehículo QA");data.put("grupoId",8);data.put("auxiliarId",8);data.put("unidadId","UEEA");
  var row=create("activos-fijos",data,t);
  mvc.perform(post("/api/activos-fijos").header("Authorization","Bearer "+t).contentType(MediaType.APPLICATION_JSON).content(mapper.writeValueAsString(data))).andExpect(status().isConflict());
  data.put("grupoId",1);
  mvc.perform(put("/api/activos-fijos/"+row.path("id").asText()).header("Authorization","Bearer "+t).contentType(MediaType.APPLICATION_JSON).content(mapper.writeValueAsString(data))).andExpect(status().isBadRequest());
  mvc.perform(delete("/api/activos-fijos/"+row.path("id").asText()).header("Authorization","Bearer "+t)).andExpect(status().isNoContent());
 }
 @Test void codigosYVidasObservados() throws Exception {
  int[][] values={{1,1,40},{12,12,4},{17,17,20},{23,23,5},{28,28,8},{34,34,10},{39,40,0}};
  for(int[] v:values)mvc.perform(get("/api/grupos-contables/"+v[0])).andExpect(status().isOk()).andExpect(jsonPath("$.codigo").value(String.valueOf(v[1]))).andExpect(jsonPath("$.vidaUtil").value(v[2]));
  mvc.perform(get("/api/auxiliares/18")).andExpect(status().isOk()).andExpect(jsonPath("$.codigo").value("1")).andExpect(jsonPath("$.descripcion").value("AULAS"));
 }
 @Test void todasLasOpcionesTienenAuxiliaresYSeFiltranPorGrupo() throws Exception {
  for(int id=1;id<=39;id++){
   var result=mvc.perform(get("/api/auxiliares").param("grupoId",String.valueOf(id))).andExpect(status().isOk()).andReturn();
   var rows=mapper.readTree(result.getResponse().getContentAsString());
   assertTrue(rows.size()>0,"Grupo sin auxiliares: "+id);
   for(var row:rows)assertEquals(id,row.path("grupoId").asInt());
  }
  mvc.perform(get("/api/auxiliares").param("grupoId","1")).andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(8)).andExpect(jsonPath("$[0].descripcion").value("AULAS"));
 }
 @Test void oficinaYResponsablesDeReferencia() throws Exception {
  mvc.perform(get("/api/oficinas/1")).andExpect(status().isOk()).andExpect(jsonPath("$.nombre").value("Secretaria")).andExpect(jsonPath("$.observacion").value("administrativa")).andExpect(jsonPath("$.estado").value("INACTIVO"));
  mvc.perform(get("/api/responsables").param("oficinaId","1")).andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(8)).andExpect(jsonPath("$[0].ci").value("0000000"));
  String t=token();
  var office=create("oficinas",Map.of("codigo","QA-OFF","nombre","Oficina QA","unidadId","UEEA","estado","ACTIVO"),t);
  String id=office.path("id").asText();
  var person=create("responsables",Map.of("codigo","1","nombre","Responsable QA","ci","0000999","expedido","PTS","oficinaId",Long.parseLong(id),"estado","ACTIVO"),t);
  mvc.perform(get("/api/responsables").param("oficinaId",id)).andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(1));
  mvc.perform(put("/api/responsables/"+person.path("id").asText()).header("Authorization","Bearer "+t).contentType(MediaType.APPLICATION_JSON).content(mapper.writeValueAsString(Map.of("codigo","1","nombre","Responsable QA","oficinaId",Long.parseLong(id),"estado","INACTIVO")))).andExpect(status().isOk()).andExpect(jsonPath("$.estado").value("INACTIVO"));
  mvc.perform(delete("/api/responsables/"+person.path("id").asText()).header("Authorization","Bearer "+t)).andExpect(status().isNoContent());
  mvc.perform(delete("/api/oficinas/"+id).header("Authorization","Bearer "+t)).andExpect(status().isNoContent());
 }
 @Test void diezOficinasConOchoResponsablesCadaUna() throws Exception {
  var response=mvc.perform(get("/api/oficinas").param("unidadId","UEEA")).andExpect(status().isOk()).andReturn();
  var offices=mapper.readTree(response.getResponse().getContentAsString());
  assertEquals(10,offices.size());
  for(var office:offices){
   String officeId=office.path("id").asText();
   var result=mvc.perform(get("/api/responsables").param("oficinaId",officeId)).andExpect(status().isOk()).andReturn();
   var people=mapper.readTree(result.getResponse().getContentAsString());
   assertEquals(8,people.size(),"Responsables de oficina "+officeId);
   for(var p:people){
    assertEquals(officeId,p.path("oficinaId").asText());
    for(String k:java.util.List.of("codigo","nombre","cargo","ci","expedido","estado"))assertFalse(p.path(k).asText().isBlank(),k);
   }
  }
 }
 @Test void reportesConDatosYFiltrosCombinados() throws Exception {
  mvc.perform(get("/api/reportes/activos")).andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(20));
  mvc.perform(get("/api/reportes/activos").param("unidadId","UEEA")).andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(19));
  mvc.perform(get("/api/reportes/activos").param("unidadId","UEEA").param("grupoId","8").param("auxiliarId","8").param("oficinaId","2").param("responsableId","9")).andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(1)).andExpect(jsonPath("$[0].codigo").value("019"));
  mvc.perform(get("/api/reportes/activos").param("activoId","19").param("desde","2026").param("hasta","2026")).andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(0));
  mvc.perform(get("/api/reportes/activos").param("desde","2026").param("hasta","2024")).andExpect(status().isBadRequest());
 }
 @Test void unidadesDeReferenciaYSeleccion() throws Exception {
  for(String unit:java.util.List.of("RRHH","UEEA","UETF","pos","RR","HH"))
   mvc.perform(get("/api/unidades-admin/0~"+unit+"/seleccionar")).andExpect(status().isOk()).andExpect(jsonPath("$.UNIDAD").value(unit));
  mvc.perform(get("/api/unidades-admin/0~HH")).andExpect(status().isOk()).andExpect(jsonPath("$.DESCRIP").value("AGUA DE CASTILLA")).andExpect(jsonPath("$.CIUDAD").value("PORCO"));
  String t=token();
  mvc.perform(delete("/api/unidades-admin/0~UEEA").header("Authorization","Bearer "+t)).andExpect(status().isConflict());
 }
 @Test void avisosDeActivoComoReferencia() throws Exception {
  String t=token();
  for(String body:java.util.List.of("{}", "{\"codigo\":\"   \",\"descripcion\":\"Prueba\"}")){
   mvc.perform(post("/api/activos-fijos").header("Authorization","Bearer "+t).contentType(MediaType.APPLICATION_JSON).content(body)).andExpect(status().isBadRequest()).andExpect(jsonPath("$.mensaje").value("El codigo no puede quedar vacio"));
  }
  mvc.perform(post("/api/activos-fijos").header("Authorization","Bearer "+t).contentType(MediaType.APPLICATION_JSON).content("{\"codigo\":\"QA-AVISO\",\"descripcion\":\"\"}")).andExpect(status().isBadRequest()).andExpect(jsonPath("$.mensaje").value("El activo debe tener necesariamente una descripción."));
 }
 @Test void catalogosIndividualesEnSwaggerYCrud() throws Exception {
  String t=token();
  crud("configuraciones",mapper.readValue("{\"entidad\":\"QA\",\"unidad\":\"QA\",\"usuario\":\"qa\",\"descEnt\":\"Entidad QA\"}",new com.fasterxml.jackson.core.type.TypeReference<Map<String,Object>>(){}),"descEnt","QA actualizado",t);
  crud("cuentas-partidas",mapper.readValue("{\"codCont\":99,\"partida\":\"QA01\",\"gestion\":2026}",new com.fasterxml.jackson.core.type.TypeReference<Map<String,Object>>(){}),"partida","QA actualizado",t);
  crud("data",mapper.readValue("{\"data\":\"Dato QA\"}",new com.fasterxml.jackson.core.type.TypeReference<Map<String,Object>>(){}),"data","QA actualizado",t);
  crud("departamentos",mapper.readValue("{\"codigo\":99,\"descripcion\":\"Departamento QA\",\"sigla\":\"QA\"}",new com.fasterxml.jackson.core.type.TypeReference<Map<String,Object>>(){}),"descripcion","QA actualizado",t);
  crud("estructuras-entidad",mapper.readValue("{\"gestion\":2026,\"sectorEnt\":99,\"subsecEnt\":1,\"areaEnt\":1,\"subareaEnt\":1,\"nivelInst\":1,\"desEstruc\":\"Estructura QA\"}",new com.fasterxml.jackson.core.type.TypeReference<Map<String,Object>>(){}),"desEstruc","QA actualizado",t);
  crud("objetos-gasto",mapper.readValue("{\"gestion\":2026,\"partida\":\"QA01\",\"descrip\":\"Objeto QA\"}",new com.fasterxml.jackson.core.type.TypeReference<Map<String,Object>>(){}),"descrip","QA actualizado",t);
  crud("reportes",mapper.readValue("{\"reportName\":\"Reporte QA exclusivo\",\"modType\":\"activos\",\"notes\":\"Prueba\"}",new com.fasterxml.jackson.core.type.TypeReference<Map<String,Object>>(){}),"notes","QA actualizado",t);
  crud("usuarios",mapper.readValue("{\"usuario\":\"qa-exclusivo\",\"completo\":\"Usuario QA\",\"tipo\":false}",new com.fasterxml.jackson.core.type.TypeReference<Map<String,Object>>(){}),"completo","QA actualizado",t);
  var spec=mapper.readTree(mvc.perform(get("/v3/api-docs")).andExpect(status().isOk()).andReturn().getResponse().getContentAsString());
  for(String r:java.util.List.of("configuraciones","cuentas-partidas","data","departamentos","estructuras-entidad","objetos-gasto","reportes","usuarios","generar-reportes")){
   var paths=spec.path("paths");assertTrue(paths.path("/api/"+r).has("post"),r);assertTrue(paths.path("/api/"+r+"/{id}").has("put"),r);
  }
  var report=create("generar-reportes",Map.of("recurso","activos-fijos","titulo","QA informe","filtros",Map.of("unidadId","UEEA")),t);
  assertEquals(19,report.path("registros").asInt());
  mvc.perform(delete("/api/generar-reportes/"+report.path("id").asText()).header("Authorization","Bearer "+t)).andExpect(status().isNoContent());
  var d=Map.<String,Object>of("codigo",99,"descripcion","Departamento QA");
  var row=create("departamentos",d,t);
  mvc.perform(post("/api/departamentos").header("Authorization","Bearer "+t).contentType(MediaType.APPLICATION_JSON).content(mapper.writeValueAsString(d))).andExpect(status().isConflict());
  mvc.perform(delete("/api/departamentos/"+row.path("id").asText()).header("Authorization","Bearer "+t)).andExpect(status().isNoContent());
 }
 @Test void reportesRespaldosYLocalizacion() throws Exception {
  String t=token();
  mvc.perform(get("/api/reportes")).andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(8));
  mvc.perform(get("/api/respaldos/1")).andExpect(status().isOk()).andExpect(jsonPath("$.datos.activos-fijos.length()").value(20)).andExpect(jsonPath("$.usuario").value("SISTEMA"));
  var backup=create("respaldos",Map.of("nombre","QA respaldo","usuario","admin"),t);
  String id=backup.path("id").asText();
  mvc.perform(post("/api/respaldos/"+id+"/copiar-a").header("Authorization","Bearer "+t)).andExpect(status().isOk()).andExpect(jsonPath("$.datos.reportes.length()").value(8));
  mvc.perform(delete("/api/respaldos/"+id).header("Authorization","Bearer "+t)).andExpect(status().isNoContent());
  mvc.perform(put("/api/localizacion-bd/1").header("Authorization","Bearer "+t).contentType(MediaType.APPLICATION_JSON).content("{\"directorio\":\"QA/directorio\"}")).andExpect(status().isOk()).andExpect(jsonPath("$.directorio").value("QA/directorio"));
  mvc.perform(get("/api/localizacion-bd/1")).andExpect(status().isOk()).andExpect(jsonPath("$.directorio").value("QA/directorio"));
 }
 @Test void auxiliarCodigoAutomaticoEInmutable() throws Exception {
  String t=token();
  var first=create("auxiliares",Map.of("descripcion","QA auxiliar automático","grupoId",9,"codigo","999"),t);
  var second=create("auxiliares",Map.of("descripcion","QA auxiliar siguiente","grupoId",9),t);
  assertEquals("4",first.path("codigo").asText());
  assertEquals("5",second.path("codigo").asText());
  String path="/api/auxiliares/"+first.path("id").asText();
  mvc.perform(put(path).header("Authorization","Bearer "+t).contentType(MediaType.APPLICATION_JSON).content("{\"codigo\":\"999\",\"descripcion\":\"QA editado\",\"grupoId\":9}")).andExpect(status().isBadRequest());
  mvc.perform(put(path).header("Authorization","Bearer "+t).contentType(MediaType.APPLICATION_JSON).content("{\"descripcion\":\"QA editado\",\"grupoId\":9}")).andExpect(status().isOk()).andExpect(jsonPath("$.codigo").value("4"));
  mvc.perform(post("/api/auxiliares").header("Authorization","Bearer "+t).contentType(MediaType.APPLICATION_JSON).content("{\"descripcion\":\"qa editado\",\"grupoId\":9}")).andExpect(status().isConflict());
  mvc.perform(delete(path).header("Authorization","Bearer "+t)).andExpect(status().isNoContent());
  mvc.perform(delete("/api/auxiliares/"+second.path("id").asText()).header("Authorization","Bearer "+t)).andExpect(status().isNoContent());
 }
 @Test void codigosInicialesSinPrefijoYUnicos() throws Exception {
  for(String resource:java.util.List.of("grupos-contables","auxiliares","activos-fijos","responsables","estados","organismos-financiadores")){
   var result=mvc.perform(get("/api/"+resource)).andExpect(status().isOk()).andReturn();
   var rows=mapper.readTree(result.getResponse().getContentAsString());
   var keys=new java.util.HashSet<String>();
   for(var row:rows){
    assertFalse(row.path("codigo").asText().contains("DEMO"),resource);
    assertTrue(keys.add(row.path("grupoId").asText("")+"|"+row.path("oficinaId").asText("")+"|"+row.path("unidadId").asText("")+"|"+row.path("codigo").asText()),resource);
   }
  }
 }
}
