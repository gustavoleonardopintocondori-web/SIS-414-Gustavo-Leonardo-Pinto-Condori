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
import io.swagger.v3.oas.annotations.media.Schema;
@RestController
@RequestMapping("/api/auxiliares")
@Tag(name="Catálogos de demostración")
public class AuxiliarController {
 private static final String R="auxiliares";
 private final Store store;
 public AuxiliarController(Store store){this.store=store;}
 @Schema(description="Campos provisionales de demostración; no son el esquema DBF oficial")
 public record Datos(@Schema(description="Código generado por el servidor al crear; inmutable al editar") String codigo, @NotBlank String descripcion, @NotNull @Positive Long grupoId){}
 @GetMapping @Operation(summary="Auxiliar - Listar")
 public List<Map<String,Object>> listar(@RequestParam(name="grupoId",required=false) Long grupoId){return store.list(R).stream().filter(row->grupoId==null||grupoId.toString().equals(Objects.toString(row.get("grupoId"),""))).sorted(Comparator.comparing(row->{String c=Objects.toString(row.get("codigo"),"");try{return String.format("%010d",Integer.parseInt(c));}catch(NumberFormatException e){return c;}})).toList();}
 @GetMapping("/{id}") @Operation(summary="Auxiliar - Obtener por id")
 public Map<String,Object> obtener(@PathVariable("id") long id){return store.find(R,id);}
 private int sequence(String code){
  var m=java.util.regex.Pattern.compile("^(?:DEMO-A?)?(\\d+)$",java.util.regex.Pattern.CASE_INSENSITIVE).matcher(code.trim());
  if(!m.matches())return 0;
  try{return Integer.parseInt(m.group(1));}catch(NumberFormatException e){return 0;}
 }
 private boolean sameGroup(Map<String,Object> row,Long group){return group.toString().equals(Objects.toString(row.get("grupoId"),""));}
 private void validateName(Datos d,Long id){
  store.find("grupos-contables",d.grupoId());
  if(store.list(R).stream().anyMatch(row->sameGroup(row,d.grupoId())&&!Objects.equals(id,((Number)row.get("id")).longValue())&&d.descripcion().trim().equalsIgnoreCase(Objects.toString(row.get("descripcion"),"").trim())))
   throw new ResponseStatusException(HttpStatus.CONFLICT,"Ya existe un auxiliar con ese nombre en el grupo.");
 }
 @PostMapping @ResponseStatus(HttpStatus.CREATED) @SecurityRequirement(name="demoBearer") @Operation(summary="Auxiliar - Nuevo con código automático")
 public synchronized Map<String,Object> crear(@Valid @RequestBody Datos data){
  validateName(data,null);
  int max=store.list(R).stream().filter(r->sameGroup(r,data.grupoId())).mapToInt(r->sequence(Objects.toString(r.get("codigo"),""))).max().orElse(0);
  if(max==Integer.MAX_VALUE)throw new ResponseStatusException(HttpStatus.CONFLICT,"No hay códigos disponibles.");
  return store.createUnique(R,Map.of("codigo",String.valueOf(max+1),"descripcion",data.descripcion().trim(),"grupoId",data.grupoId()),List.of("grupoId","codigo"));
 }
 @PutMapping("/{id}") @SecurityRequirement(name="demoBearer") @Operation(summary="Auxiliar - Modificar nombre; código fijo")
 public synchronized Map<String,Object> modificar(@PathVariable("id") long id,@Valid @RequestBody Datos data){
  var old=store.find(R,id);
  if(!sameGroup(old,data.grupoId()))throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"No se puede cambiar el grupo de un auxiliar existente.");
  String code=Objects.toString(old.get("codigo"),"");
  if(data.codigo()!=null&&!data.codigo().isBlank()&&!code.equals(data.codigo().trim()))throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"El código del auxiliar no se puede modificar.");
  validateName(data,id);
  return store.update(R,id,Map.of("codigo",code,"descripcion",data.descripcion().trim(),"grupoId",data.grupoId()));
 }
 @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) @SecurityRequirement(name="demoBearer") @Operation(summary="Auxiliar - Eliminar (demo)")
 public void eliminar(@PathVariable("id") long id){store.delete(R,id);}
 
}
