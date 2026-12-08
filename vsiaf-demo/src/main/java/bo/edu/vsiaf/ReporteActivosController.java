package bo.edu.vsiaf;
import java.util.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;

@RestController
@RequestMapping("/api/reportes/activos")
@Tag(name="Reportes de activos")
class ReporteActivosController {
 private final Store store;
 ReporteActivosController(Store store){this.store=store;}
 @GetMapping
 @Operation(summary="Generar reporte de activos por unidad, catálogos y año de incorporación")
 public List<Map<String,Object>> generar(@RequestParam Map<String,String> f){
  int desde=year(f.get("desde")),hasta=year(f.get("hasta"));
  if(desde>0&&hasta>0&&desde>hasta)throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"El año inicial no puede ser mayor al final.");
  return store.list("activos-fijos").stream().filter(row->{
   for(String k:List.of("unidadId","grupoId","auxiliarId","oficinaId","responsableId","activoId")){
    String v=f.get(k);if(v!=null&&!v.isBlank()&&!v.equals(Objects.toString(row.get(k.equals("activoId")?"id":k),"")))return false;
   }
   if(desde==0&&hasta==0)return true;
   String fecha=Objects.toString(row.get("fechaAdquisicion"),"");
   if(fecha.length()<4)return false;
   try{int y=Integer.parseInt(fecha.substring(0,4));return (desde==0||y>=desde)&&(hasta==0||y<=hasta);}catch(NumberFormatException e){return false;}
  }).toList();
 }
 private int year(String v){
  if(v==null||v.isBlank())return 0;
  try{int y=Integer.parseInt(v);if(y>=0&&y<=9999)return y;}catch(NumberFormatException ignored){}
  throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Año inválido.");
 }
}
