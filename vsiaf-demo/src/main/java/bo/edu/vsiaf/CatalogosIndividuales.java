package bo.edu.vsiaf;
import java.util.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.core.type.TypeReference;

@RestController
@RequestMapping("/api/configuraciones")
@Tag(name="Configuraciones")
class ConfiguracionesCatalogController {
 private final Store store; private final ObjectMapper mapper;
 ConfiguracionesCatalogController(Store store,ObjectMapper mapper){this.store=store;this.mapper=mapper;}
 @io.swagger.v3.oas.annotations.media.Schema(name="ConfiguracionesCatalogControllerDatos")
 public record Datos(@NotBlank String entidad, String descEnt, @NotBlank String unidad, String descUni, String usuario){}
 private Map<String,Object> body(Datos data){var m=mapper.convertValue(data,new TypeReference<LinkedHashMap<String,Object>>(){});m.remove("psw");return m;}
 @GetMapping @Operation(summary="Listar Configuraciones") public List<Map<String,Object>> listar(){return store.list("configuraciones");}
 @GetMapping("/{id}") @Operation(summary="Consultar por ID") public Map<String,Object> obtener(@PathVariable("id") long id){return store.find("configuraciones",id);}
 @PostMapping @ResponseStatus(HttpStatus.CREATED) @SecurityRequirement(name="demoBearer") @Operation(summary="Nuevo registro") public Map<String,Object> crear(@Valid @RequestBody Datos data){return store.createUnique("configuraciones",body(data),List.of("entidad","unidad","usuario"));}
 @PutMapping("/{id}") @SecurityRequirement(name="demoBearer") @Operation(summary="Modificar registro") public Map<String,Object> modificar(@PathVariable("id") long id,@Valid @RequestBody Datos data){return store.updateUnique("configuraciones",id,body(data),List.of("entidad","unidad","usuario"));}
 @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) @SecurityRequirement(name="demoBearer") @Operation(summary="Eliminar registro") public void eliminar(@PathVariable("id") long id){store.delete("configuraciones",id);}
}
@RestController
@RequestMapping("/api/cuentas-partidas")
@Tag(name="Cuentas y partidas")
class CuentasPartidasCatalogController {
 private final Store store; private final ObjectMapper mapper;
 CuentasPartidasCatalogController(Store store,ObjectMapper mapper){this.store=store;this.mapper=mapper;}
 @io.swagger.v3.oas.annotations.media.Schema(name="CuentasPartidasCatalogControllerDatos")
 public record Datos(@NotNull Integer codCont, @NotBlank String partida, @NotNull Integer gestion){}
 private Map<String,Object> body(Datos data){var m=mapper.convertValue(data,new TypeReference<LinkedHashMap<String,Object>>(){});m.remove("psw");return m;}
 @GetMapping @Operation(summary="Listar Cuentas y partidas") public List<Map<String,Object>> listar(){return store.list("cuentas-partidas");}
 @GetMapping("/{id}") @Operation(summary="Consultar por ID") public Map<String,Object> obtener(@PathVariable("id") long id){return store.find("cuentas-partidas",id);}
 @PostMapping @ResponseStatus(HttpStatus.CREATED) @SecurityRequirement(name="demoBearer") @Operation(summary="Nuevo registro") public Map<String,Object> crear(@Valid @RequestBody Datos data){return store.createUnique("cuentas-partidas",body(data),List.of("codCont","partida","gestion"));}
 @PutMapping("/{id}") @SecurityRequirement(name="demoBearer") @Operation(summary="Modificar registro") public Map<String,Object> modificar(@PathVariable("id") long id,@Valid @RequestBody Datos data){return store.updateUnique("cuentas-partidas",id,body(data),List.of("codCont","partida","gestion"));}
 @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) @SecurityRequirement(name="demoBearer") @Operation(summary="Eliminar registro") public void eliminar(@PathVariable("id") long id){store.delete("cuentas-partidas",id);}
}
@RestController
@RequestMapping("/api/data")
@Tag(name="Datos auxiliares")
class DatosAuxiliaresCatalogController {
 private final Store store; private final ObjectMapper mapper;
 DatosAuxiliaresCatalogController(Store store,ObjectMapper mapper){this.store=store;this.mapper=mapper;}
 @io.swagger.v3.oas.annotations.media.Schema(name="DatosAuxiliaresCatalogControllerDatos")
 public record Datos(@NotBlank String data){}
 private Map<String,Object> body(Datos data){var m=mapper.convertValue(data,new TypeReference<LinkedHashMap<String,Object>>(){});m.remove("psw");return m;}
 @GetMapping @Operation(summary="Listar Datos auxiliares") public List<Map<String,Object>> listar(){return store.list("data");}
 @GetMapping("/{id}") @Operation(summary="Consultar por ID") public Map<String,Object> obtener(@PathVariable("id") long id){return store.find("data",id);}
 @PostMapping @ResponseStatus(HttpStatus.CREATED) @SecurityRequirement(name="demoBearer") @Operation(summary="Nuevo registro") public Map<String,Object> crear(@Valid @RequestBody Datos data){return store.createUnique("data",body(data),List.of("data"));}
 @PutMapping("/{id}") @SecurityRequirement(name="demoBearer") @Operation(summary="Modificar registro") public Map<String,Object> modificar(@PathVariable("id") long id,@Valid @RequestBody Datos data){return store.updateUnique("data",id,body(data),List.of("data"));}
 @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) @SecurityRequirement(name="demoBearer") @Operation(summary="Eliminar registro") public void eliminar(@PathVariable("id") long id){store.delete("data",id);}
}
@RestController
@RequestMapping("/api/departamentos")
@Tag(name="Departamentos")
class DepartamentosCatalogController {
 private final Store store; private final ObjectMapper mapper;
 DepartamentosCatalogController(Store store,ObjectMapper mapper){this.store=store;this.mapper=mapper;}
 @io.swagger.v3.oas.annotations.media.Schema(name="DepartamentosCatalogControllerDatos")
 public record Datos(@NotNull Integer codigo, @NotBlank String descripcion, String sigla){}
 private Map<String,Object> body(Datos data){var m=mapper.convertValue(data,new TypeReference<LinkedHashMap<String,Object>>(){});m.remove("psw");return m;}
 @GetMapping @Operation(summary="Listar Departamentos") public List<Map<String,Object>> listar(){return store.list("departamentos");}
 @GetMapping("/{id}") @Operation(summary="Consultar por ID") public Map<String,Object> obtener(@PathVariable("id") long id){return store.find("departamentos",id);}
 @PostMapping @ResponseStatus(HttpStatus.CREATED) @SecurityRequirement(name="demoBearer") @Operation(summary="Nuevo registro") public Map<String,Object> crear(@Valid @RequestBody Datos data){return store.createUnique("departamentos",body(data),List.of("codigo"));}
 @PutMapping("/{id}") @SecurityRequirement(name="demoBearer") @Operation(summary="Modificar registro") public Map<String,Object> modificar(@PathVariable("id") long id,@Valid @RequestBody Datos data){return store.updateUnique("departamentos",id,body(data),List.of("codigo"));}
 @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) @SecurityRequirement(name="demoBearer") @Operation(summary="Eliminar registro") public void eliminar(@PathVariable("id") long id){store.delete("departamentos",id);}
}
@RestController
@RequestMapping("/api/estructuras-entidad")
@Tag(name="Estructuras de entidad")
class EstructurasEntidadCatalogController {
 private final Store store; private final ObjectMapper mapper;
 EstructurasEntidadCatalogController(Store store,ObjectMapper mapper){this.store=store;this.mapper=mapper;}
 @io.swagger.v3.oas.annotations.media.Schema(name="EstructurasEntidadCatalogControllerDatos")
 public record Datos(@NotNull Integer gestion, @NotNull Integer sectorEnt, @NotNull Integer subsecEnt, @NotNull Integer areaEnt, @NotNull Integer subareaEnt, @NotNull Integer nivelInst, @NotBlank String desEstruc, String siglaEstru, String apropiable){}
 private Map<String,Object> body(Datos data){var m=mapper.convertValue(data,new TypeReference<LinkedHashMap<String,Object>>(){});m.remove("psw");return m;}
 @GetMapping @Operation(summary="Listar Estructuras de entidad") public List<Map<String,Object>> listar(){return store.list("estructuras-entidad");}
 @GetMapping("/{id}") @Operation(summary="Consultar por ID") public Map<String,Object> obtener(@PathVariable("id") long id){return store.find("estructuras-entidad",id);}
 @PostMapping @ResponseStatus(HttpStatus.CREATED) @SecurityRequirement(name="demoBearer") @Operation(summary="Nuevo registro") public Map<String,Object> crear(@Valid @RequestBody Datos data){return store.createUnique("estructuras-entidad",body(data),List.of("gestion","sectorEnt","subsecEnt","areaEnt","subareaEnt","nivelInst"));}
 @PutMapping("/{id}") @SecurityRequirement(name="demoBearer") @Operation(summary="Modificar registro") public Map<String,Object> modificar(@PathVariable("id") long id,@Valid @RequestBody Datos data){return store.updateUnique("estructuras-entidad",id,body(data),List.of("gestion","sectorEnt","subsecEnt","areaEnt","subareaEnt","nivelInst"));}
 @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) @SecurityRequirement(name="demoBearer") @Operation(summary="Eliminar registro") public void eliminar(@PathVariable("id") long id){store.delete("estructuras-entidad",id);}
}
@RestController
@RequestMapping("/api/objetos-gasto")
@Tag(name="Objetos de gasto")
class ObjetosGastoCatalogController {
 private final Store store; private final ObjectMapper mapper;
 ObjetosGastoCatalogController(Store store,ObjectMapper mapper){this.store=store;this.mapper=mapper;}
 @io.swagger.v3.oas.annotations.media.Schema(name="ObjetosGastoCatalogControllerDatos")
 public record Datos(@NotNull Integer gestion, @NotBlank String partida, @NotBlank String descrip){}
 private Map<String,Object> body(Datos data){var m=mapper.convertValue(data,new TypeReference<LinkedHashMap<String,Object>>(){});m.remove("psw");return m;}
 @GetMapping @Operation(summary="Listar Objetos de gasto") public List<Map<String,Object>> listar(){return store.list("objetos-gasto");}
 @GetMapping("/{id}") @Operation(summary="Consultar por ID") public Map<String,Object> obtener(@PathVariable("id") long id){return store.find("objetos-gasto",id);}
 @PostMapping @ResponseStatus(HttpStatus.CREATED) @SecurityRequirement(name="demoBearer") @Operation(summary="Nuevo registro") public Map<String,Object> crear(@Valid @RequestBody Datos data){return store.createUnique("objetos-gasto",body(data),List.of("gestion","partida"));}
 @PutMapping("/{id}") @SecurityRequirement(name="demoBearer") @Operation(summary="Modificar registro") public Map<String,Object> modificar(@PathVariable("id") long id,@Valid @RequestBody Datos data){return store.updateUnique("objetos-gasto",id,body(data),List.of("gestion","partida"));}
 @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) @SecurityRequirement(name="demoBearer") @Operation(summary="Eliminar registro") public void eliminar(@PathVariable("id") long id){store.delete("objetos-gasto",id);}
}
@RestController
@RequestMapping("/api/reportes")
@Tag(name="Reportes guardados")
class ReportesGuardadosCatalogController {
 private final Store store; private final ObjectMapper mapper;
 ReportesGuardadosCatalogController(Store store,ObjectMapper mapper){this.store=store;this.mapper=mapper;}
 @io.swagger.v3.oas.annotations.media.Schema(name="ReportesGuardadosCatalogControllerDatos")
 public record Datos(@NotBlank String reportName, String contents, @NotBlank String modType, String notes){}
 private Map<String,Object> body(Datos data){var m=mapper.convertValue(data,new TypeReference<LinkedHashMap<String,Object>>(){});m.remove("psw");return m;}
 @GetMapping @Operation(summary="Listar Reportes guardados") public List<Map<String,Object>> listar(){return store.list("reportes");}
 @GetMapping("/{id}") @Operation(summary="Consultar por ID") public Map<String,Object> obtener(@PathVariable("id") long id){return store.find("reportes",id);}
 @PostMapping @ResponseStatus(HttpStatus.CREATED) @SecurityRequirement(name="demoBearer") @Operation(summary="Nuevo registro") public Map<String,Object> crear(@Valid @RequestBody Datos data){return store.createUnique("reportes",body(data),List.of("reportName","modType"));}
 @PutMapping("/{id}") @SecurityRequirement(name="demoBearer") @Operation(summary="Modificar registro") public Map<String,Object> modificar(@PathVariable("id") long id,@Valid @RequestBody Datos data){return store.updateUnique("reportes",id,body(data),List.of("reportName","modType"));}
 @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) @SecurityRequirement(name="demoBearer") @Operation(summary="Eliminar registro") public void eliminar(@PathVariable("id") long id){store.delete("reportes",id);}
}
@RestController
@RequestMapping("/api/usuarios")
@Tag(name="Usuarios del sistema (demo)")
class UsuariosCatalogController {
 private final Store store; private final ObjectMapper mapper;
 UsuariosCatalogController(Store store,ObjectMapper mapper){this.store=store;this.mapper=mapper;}
 @io.swagger.v3.oas.annotations.media.Schema(name="UsuariosCatalogControllerDatos")
 public record Datos(@NotBlank String usuario, @NotBlank String completo, String des, @com.fasterxml.jackson.annotation.JsonProperty(access=com.fasterxml.jackson.annotation.JsonProperty.Access.WRITE_ONLY) String psw, Boolean tipo, String grupo, String usuar){}
 private Map<String,Object> body(Datos data){var m=mapper.convertValue(data,new TypeReference<LinkedHashMap<String,Object>>(){});m.remove("psw");return m;}
 @GetMapping @Operation(summary="Listar Usuarios del sistema (demo)") public List<Map<String,Object>> listar(){return store.list("usuarios");}
 @GetMapping("/{id}") @Operation(summary="Consultar por ID") public Map<String,Object> obtener(@PathVariable("id") long id){return store.find("usuarios",id);}
 @PostMapping @ResponseStatus(HttpStatus.CREATED) @SecurityRequirement(name="demoBearer") @Operation(summary="Nuevo registro") public Map<String,Object> crear(@Valid @RequestBody Datos data){return store.createUnique("usuarios",body(data),List.of("usuario"));}
 @PutMapping("/{id}") @SecurityRequirement(name="demoBearer") @Operation(summary="Modificar registro") public Map<String,Object> modificar(@PathVariable("id") long id,@Valid @RequestBody Datos data){return store.updateUnique("usuarios",id,body(data),List.of("usuario"));}
 @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) @SecurityRequirement(name="demoBearer") @Operation(summary="Eliminar registro") public void eliminar(@PathVariable("id") long id){store.delete("usuarios",id);}
}
@RestController @RequestMapping("/api/localizacion-bd") @Tag(name="Localización BD")
class LocalizacionCatalogController {
 private final Store store;
 LocalizacionCatalogController(Store store){this.store=store;}
 public record Directorio(@NotBlank @Size(max=250) String directorio){}
 @GetMapping @Operation(summary="Consultar conexión actual y directorio de referencia") public List<Map<String,Object>> listar(){
  var preferences=store.list("localizacion-bd");
  String path=preferences.isEmpty()?"C:\\vsiaf\\":Objects.toString(preferences.get(0).get("directorio"),"");
  return List.of(Map.of("id",1,"motor","H2 (demostración)","estado","CONECTADO","persistencia","Temporal en memoria","url","vsiaf-api-l7ws.onrender.com","directorio",path,"modo","Directorio de referencia; no cambia la conexión real"));
 }
 @GetMapping("/{id}") @Operation(summary="Consultar conexión por ID") public Map<String,Object> obtener(@PathVariable("id") long id){if(id!=1)throw new ResponseStatusException(HttpStatus.NOT_FOUND);return listar().get(0);}
 @PutMapping("/1") @SecurityRequirement(name="demoBearer") @Operation(summary="Guardar directorio de referencia compartido") public synchronized Map<String,Object> guardar(@Valid @RequestBody Directorio d){
  var current=store.list("localizacion-bd");var data=Map.of("directorio",d.directorio().trim());
  if(current.isEmpty())store.create("localizacion-bd",data);else store.update("localizacion-bd",((Number)current.get(0).get("id")).longValue(),data);
  return obtener(1);
 }
}
@RestController @RequestMapping("/api/generar-reportes") @Tag(name="Generar reportes")
class GenerarReportesCatalogController {
 private final Store store;private final ReporteActivosController reportes;
 GenerarReportesCatalogController(Store store,ReporteActivosController reportes){this.store=store;this.reportes=reportes;}
 @io.swagger.v3.oas.annotations.media.Schema(name="GenerarReportesCatalogControllerDatos")
 public record Datos(@NotBlank String recurso,@NotBlank String titulo,String observacion,Map<String,String> filtros){}
 @GetMapping @Operation(summary="Listar reportes generados") public List<Map<String,Object>> listar(){return store.list("generar-reportes");}
 @GetMapping("/{id}") @Operation(summary="Consultar reporte generado") public Map<String,Object> obtener(@PathVariable("id") long id){return store.find("generar-reportes",id);}
 private Map<String,Object> generar(Datos d){
  if(!"activos-fijos".equals(d.recurso()))throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Seleccione activos-fijos.");
  Map<String,String> filtros=d.filtros()==null?Map.of():d.filtros();
  var rows=reportes.generar(filtros);
  var m=new LinkedHashMap<String,Object>();m.put("recurso",d.recurso());m.put("titulo",d.titulo());m.put("observacion",d.observacion());m.put("filtros",filtros);m.put("generadoEn",java.time.Instant.now().toString());m.put("registros",rows.size());m.put("datos",rows);return m;
 }
 @PostMapping @ResponseStatus(HttpStatus.CREATED) @SecurityRequirement(name="demoBearer") @Operation(summary="Generar y guardar reporte filtrado") public Map<String,Object> crear(@Valid @RequestBody Datos d){return store.createUnique("generar-reportes",generar(d),List.of("titulo","recurso"));}
 @PutMapping("/{id}") @SecurityRequirement(name="demoBearer") @Operation(summary="Regenerar reporte") public Map<String,Object> modificar(@PathVariable("id") long id,@Valid @RequestBody Datos d){return store.updateUnique("generar-reportes",id,generar(d),List.of("titulo","recurso"));}
 @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) @SecurityRequirement(name="demoBearer") @Operation(summary="Eliminar reporte generado") public void eliminar(@PathVariable("id") long id){store.delete("generar-reportes",id);}
}
