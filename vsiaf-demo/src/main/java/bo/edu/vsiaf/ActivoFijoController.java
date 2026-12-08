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
@RequestMapping("/api/activos-fijos")
@Tag(name="Activos Fijos")
public class ActivoFijoController {
 private static final String R="activos-fijos";
 private final Store store;
 public ActivoFijoController(Store store){this.store=store;}
 @Schema(description="Campos provisionales de demostración; no son el esquema DBF oficial")
 public record Datos(@NotBlank String codigo, @NotBlank String descripcion, @PositiveOrZero java.math.BigDecimal valorAdquisicion, String fechaAdquisicion, Long estadoId, String unidadId, String codigoAdt, Long grupoId, Long auxiliarId, Long oficinaId, Long responsableId, String cargo, String observaciones, String rube, Long organismoId, String convenio, @PositiveOrZero java.math.BigDecimal depAcuInicial, Boolean aprobado, Boolean depreciar, Boolean actualizar){}
 @GetMapping @Operation(summary="ActivoFijo - Listar")
 public List<Map<String,Object>> listar(){return store.list(R);}
 @GetMapping("/{id}") @Operation(summary="ActivoFijo - Obtener por id")
 public Map<String,Object> obtener(@PathVariable("id") long id){return store.find(R,id);}
 @PostMapping @ResponseStatus(HttpStatus.CREATED) @SecurityRequirement(name="demoBearer") @Operation(summary="ActivoFijo - Nuevo")
 public synchronized Map<String,Object> crear(@Valid @RequestBody Datos data){validar(data,null);return store.create(R,data);}
 @PutMapping("/{id}") @SecurityRequirement(name="demoBearer") @Operation(summary="ActivoFijo - Modificar")
 public synchronized Map<String,Object> modificar(@PathVariable("id") long id,@Valid @RequestBody Datos data){validar(data,id);return store.update(R,id,data);}
 private Map<String,Object> reference(String resource,Long id){
  return id==null?null:store.find(resource,id);
 }
 private void validar(Datos d,Long id){
  String unit=Objects.toString(d.unidadId(),"").trim();
  boolean duplicate=store.list(R).stream().anyMatch(row->!Objects.equals(id,((Number)row.get("id")).longValue())&&d.codigo().trim().equalsIgnoreCase(Objects.toString(row.get("codigo"),"").trim())&&unit.equalsIgnoreCase(Objects.toString(row.get("unidadId"),"").trim()));
  if(duplicate)throw new ResponseStatusException(HttpStatus.CONFLICT,"Ya existe un activo con ese código en la unidad.");
  reference("grupos-contables",d.grupoId());
  Map<String,Object> aux=reference("auxiliares",d.auxiliarId());
  if(aux!=null&&(d.grupoId()==null||!d.grupoId().toString().equals(Objects.toString(aux.get("grupoId"),""))))throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"El auxiliar no pertenece al grupo seleccionado.");
  reference("oficinas",d.oficinaId());
  Map<String,Object> resp=reference("responsables",d.responsableId());
  if(resp!=null&&(d.oficinaId()==null||!d.oficinaId().toString().equals(Objects.toString(resp.get("oficinaId"),""))))throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"El responsable no pertenece a la oficina seleccionada.");
  reference("estados",d.estadoId());reference("organismos-financiadores",d.organismoId());
 }
 @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) @SecurityRequirement(name="demoBearer") @Operation(summary="ActivoFijo - Eliminar (demo)")
 public void eliminar(@PathVariable("id") long id){store.delete(R,id);}
 
 public record Traslado(@NotBlank String unidadDestino,String fecha,String motivo){}
 @PostMapping("/{id}/transferir") @SecurityRequirement(name="demoBearer") @Operation(summary="Transferir activo a otra unidad (demo)")
 public Map<String,Object> transferir(@PathVariable("id") long id,@Valid @RequestBody Traslado data){
  return store.transferAsset(id,data.unidadDestino(),data.fecha(),data.motivo());
 }
 @GetMapping("/{id}/ficha") @Operation(summary="Ficha del activo fijo (datos registrados)")
 public Map<String,Object> ficha(@PathVariable("id") long id){return store.find(R,id);}
 @GetMapping("/{id}/anterior") @Operation(summary="Anterior")
 public Map<String,Object> anterior(@PathVariable("id") long id){return store.list(R).stream().filter(x->((Number)x.get("id")).longValue()<id).reduce((a,b)->b).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"No hay anterior"));}
 @GetMapping("/{id}/siguiente") @Operation(summary="Siguiente")
 public Map<String,Object> siguiente(@PathVariable("id") long id){return store.list(R).stream().filter(x->((Number)x.get("id")).longValue()>id).findFirst().orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"No hay siguiente"));}
 @GetMapping("/primero") @Operation(summary="Primero")
 public Map<String,Object> primero(){return store.list(R).stream().findFirst().orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND));}
 @GetMapping("/ultimo") @Operation(summary="Último")
 public Map<String,Object> ultimo(){return store.list(R).stream().reduce((a,b)->b).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND));}
 @GetMapping("/buscar") @Operation(summary="Buscar por código o descripción")
 public List<Map<String,Object>> buscar(@RequestParam("texto") String texto){String t=texto.toLowerCase(Locale.ROOT);return store.list(R).stream().filter(x->String.valueOf(x.get("codigo")).toLowerCase(Locale.ROOT).contains(t)||String.valueOf(x.get("descripcion")).toLowerCase(Locale.ROOT).contains(t)).toList();}

}
