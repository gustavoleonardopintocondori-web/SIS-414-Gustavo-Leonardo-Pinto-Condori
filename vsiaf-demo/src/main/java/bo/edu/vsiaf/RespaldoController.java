package bo.edu.vsiaf;
import java.util.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
@RestController @RequestMapping("/api/respaldos") @Tag(name="Respaldos BD",description="Respaldos de datos ficticios de la demo, no de la base oficial")
public class RespaldoController {
 private final Store store;private final UnidadController unidades;
 public RespaldoController(Store store,UnidadController unidades){this.store=store;this.unidades=unidades;}
 public record Nombre(String nombre,String usuario){}
 @GetMapping @Operation(summary="Respaldo - Listar") public List<Map<String,Object>> listar(){return store.list("respaldos");}
 @GetMapping("/{id}") @Operation(summary="Respaldo - Obtener por id") public Map<String,Object> obtener(@PathVariable("id") long id){return store.find("respaldos",id);}
 @PostMapping({"/respaldar",""}) @ResponseStatus(HttpStatus.CREATED) @SecurityRequirement(name="demoBearer") @Operation(summary="Respaldar datos de demostración")
 public Map<String,Object> respaldar(@RequestBody Nombre n){
  Map<String,Object> datos=new LinkedHashMap<>();
  for(String r:List.of("activos-fijos","transferencias","revalorizaciones","organismos-financiadores","motivos-baja","meses","estados","bajas","entidades","org-user","oficinas","responsables","grupos-contables","auxiliares","reportes","configuraciones","cuentas-partidas","data","departamentos","estructuras-entidad","objetos-gasto","generar-reportes","localizacion-bd"))datos.put(r,store.list(r));
  datos.put("unidades-admin",unidades.listar());
  return store.createUnique("respaldos",Map.of("nombre",n.nombre()==null||n.nombre().isBlank()?"Respaldo demo":n.nombre().trim(),"fecha",java.time.Instant.now().toString(),"usuario",Objects.toString(n.usuario(),"demo"),"datos",datos),List.of("nombre"));
 }
 @PostMapping("/{id}/copiar-a") @SecurityRequirement(name="demoBearer") @Operation(summary="Exportar copia JSON de respaldo")
 public Map<String,Object> exportar(@PathVariable("id") long id){return obtener(id);}
 @PutMapping("/{id}") @SecurityRequirement(name="demoBearer") @Operation(summary="Respaldo - Modificar nombre")
 public Map<String,Object> modificar(@PathVariable("id") long id,@RequestBody Nombre n){Map<String,Object> m=obtener(id);m.remove("id");m.put("nombre",n.nombre());if(n.nombre()==null||n.nombre().isBlank())throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Ingrese la descripción del respaldo.");return store.updateUnique("respaldos",id,m,List.of("nombre"));}
 @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) @SecurityRequirement(name="demoBearer") @Operation(summary="Respaldo - Eliminar")
 public void eliminar(@PathVariable("id") long id){store.delete("respaldos",id);}
}
