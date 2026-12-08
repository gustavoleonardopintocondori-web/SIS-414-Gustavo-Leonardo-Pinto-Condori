package bo.edu.vsiaf;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.core.type.TypeReference;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import java.util.*;
@Service
class Store {
 private final JdbcTemplate jdbc;private final ObjectMapper mapper;
 Store(JdbcTemplate jdbc,ObjectMapper mapper){this.jdbc=jdbc;this.mapper=mapper;}
 Map<String,Object> decode(long id,String json){
  try{Map<String,Object> v=mapper.readValue(json,new TypeReference<LinkedHashMap<String,Object>>(){});v.put("id",id);return v;}
  catch(Exception e){throw new IllegalStateException(e);}
 }
 String encode(Object value){try{return mapper.writeValueAsString(value);}catch(Exception e){throw new IllegalArgumentException("Datos invalidos");}}
 List<Map<String,Object>> list(String r){return jdbc.query("SELECT id,contenido FROM demo_records WHERE recurso=? ORDER BY id",(rs,n)->decode(rs.getLong(1),rs.getString(2)),r);}
 Map<String,Object> find(String r,long id){return jdbc.query("SELECT id,contenido FROM demo_records WHERE recurso=? AND id=?",(rs,n)->decode(rs.getLong(1),rs.getString(2)),r,id).stream().findFirst().orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Registro inexistente"));}
 private void checkUnique(String r,Long id,Map<String,Object> data,List<String> keys){
  if(list(r).stream().anyMatch(row->!Objects.equals(id,((Number)row.get("id")).longValue())&&keys.stream().allMatch(k->Objects.toString(row.get(k),"").trim().equalsIgnoreCase(Objects.toString(data.get(k),"").trim()))))throw new ResponseStatusException(HttpStatus.CONFLICT,"Ya existe un registro con la misma clave.");
 }
 synchronized Map<String,Object> createUnique(String r,Map<String,Object> data,List<String> keys){checkUnique(r,null,data,keys);return create(r,data);}
 synchronized Map<String,Object> updateUnique(String r,long id,Map<String,Object> data,List<String> keys){checkUnique(r,id,data,keys);return update(r,id,data);}
 synchronized Map<String,Object> create(String r,Object data){
  if(list(r).size()>=500)throw new ResponseStatusException(HttpStatus.CONFLICT,"Limite de 500 registros por modulo demo");
  long id=Objects.requireNonNull(jdbc.queryForObject("SELECT COALESCE(MAX(id),0)+1 FROM demo_records WHERE recurso=?",Long.class,r));
  jdbc.update("INSERT INTO demo_records(recurso,id,contenido) VALUES(?,?,?)",r,id,encode(data));return find(r,id);
 }
 synchronized Map<String,Object> update(String r,long id,Object data){
  if(jdbc.update("UPDATE demo_records SET contenido=? WHERE recurso=? AND id=?",encode(data),r,id)==0)throw new ResponseStatusException(HttpStatus.NOT_FOUND);
  return find(r,id);
 }
 @org.springframework.transaction.annotation.Transactional
 synchronized Map<String,Object> transferAsset(long id,String destino,String fecha,String motivo){
  Map<String,Object> asset=find("activos-fijos",id);
  if(jdbc.queryForObject("SELECT COUNT(*) FROM unidadadmin WHERE UNIDAD=? AND ESTADOUNI=1",Integer.class,destino)!=1)
   throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Seleccione una unidad administrativa activa y no ambigua.");
  String origen=Objects.toString(asset.get("unidadId"),"");
  if(origen.equals(destino))throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"El activo ya pertenece a esa unidad.");
  if(list("activos-fijos").stream().anyMatch(row->((Number)row.get("id")).longValue()!=id&&destino.equalsIgnoreCase(Objects.toString(row.get("unidadId"),""))&&Objects.toString(asset.get("codigo"),"").trim().equalsIgnoreCase(Objects.toString(row.get("codigo"),"").trim())))throw new ResponseStatusException(HttpStatus.CONFLICT,"Ya existe un activo con ese código en la unidad destino.");
  Map<String,Object> movement=new LinkedHashMap<>();
  movement.put("activoId",id);movement.put("unidadOrigen",origen);movement.put("unidadDestino",destino);movement.put("fecha",fecha);movement.put("motivo",motivo);
  create("transferencias",movement);
  asset.put("unidadId",destino);
  asset.put("oficinaId",null);asset.put("responsableId",null);asset.put("cargo","");
  return update("activos-fijos",id,asset);
 }
 private boolean referenced(String resource,String field,long id){
  return list(resource).stream().anyMatch(row->String.valueOf(id).equals(String.valueOf(row.get(field))));
 }
 private void checkDelete(String r,long id){
  boolean used=switch(r){
   case "grupos-contables" -> referenced("auxiliares","grupoId",id)||referenced("activos-fijos","grupoId",id);
   case "auxiliares" -> referenced("activos-fijos","auxiliarId",id);
   case "oficinas" -> referenced("responsables","oficinaId",id)||referenced("activos-fijos","oficinaId",id);
   case "responsables" -> referenced("activos-fijos","responsableId",id);
   case "activos-fijos" -> referenced("transferencias","activoId",id)||referenced("revalorizaciones","activoId",id)||referenced("bajas","activoId",id);
   default -> false;
  };
  if(used)throw new ResponseStatusException(HttpStatus.CONFLICT,"El registro está vinculado a otros datos. Elimine o reasigne primero los registros dependientes.");
 }
 synchronized void delete(String r,long id){checkDelete(r,id);if(jdbc.update("DELETE FROM demo_records WHERE recurso=? AND id=?",r,id)==0)throw new ResponseStatusException(HttpStatus.NOT_FOUND);}
}
