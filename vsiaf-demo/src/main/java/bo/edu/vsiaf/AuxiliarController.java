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
 public record Datos(@NotBlank String codigo, @NotBlank String descripcion, Long grupoId){}
 @GetMapping @Operation(summary="Auxiliar - Listar")
 public List<Map<String,Object>> listar(@RequestParam(name="grupoId",required=false) Long grupoId){return store.list(R).stream().filter(row->grupoId==null||grupoId.toString().equals(Objects.toString(row.get("grupoId"),""))).sorted(Comparator.comparing(row->{String c=Objects.toString(row.get("codigo"),"");try{return String.format("%010d",Integer.parseInt(c));}catch(NumberFormatException e){return c;}})).toList();}
 @GetMapping("/{id}") @Operation(summary="Auxiliar - Obtener por id")
 public Map<String,Object> obtener(@PathVariable("id") long id){return store.find(R,id);}
 @PostMapping @ResponseStatus(HttpStatus.CREATED) @SecurityRequirement(name="demoBearer") @Operation(summary="Auxiliar - Nuevo")
 public synchronized Map<String,Object> crear(@Valid @RequestBody Datos data){validate(data,null);return store.create(R,data);}
 @PutMapping("/{id}") @SecurityRequirement(name="demoBearer") @Operation(summary="Auxiliar - Modificar")
 public synchronized Map<String,Object> modificar(@PathVariable("id") long id,@Valid @RequestBody Datos data){validate(data,id);return store.update(R,id,data);}
 private void validate(Datos d,Long id){if(d.grupoId()==null)throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Seleccione un grupo contable.");store.find("grupos-contables",d.grupoId());if(store.list(R).stream().anyMatch(row->!Objects.equals(id,((Number)row.get("id")).longValue())&&d.grupoId().toString().equals(Objects.toString(row.get("grupoId"),""))&&d.codigo().trim().equalsIgnoreCase(Objects.toString(row.get("codigo"),"").trim())))throw new ResponseStatusException(HttpStatus.CONFLICT,"Ya existe ese código de auxiliar en el grupo.");if(id!=null){var old=store.find(R,id);if(!d.grupoId().toString().equals(Objects.toString(old.get("grupoId"),"")))throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"No se puede cambiar el grupo de un auxiliar existente.");}}
 @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) @SecurityRequirement(name="demoBearer") @Operation(summary="Auxiliar - Eliminar (demo)")
 public void eliminar(@PathVariable("id") long id){store.delete(R,id);}
 
}
