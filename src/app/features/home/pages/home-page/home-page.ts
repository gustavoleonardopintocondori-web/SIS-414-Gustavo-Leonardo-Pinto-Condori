import { CommonModule } from '@angular/common';
import { HttpClient } from '@angular/common/http';
import { Component, DestroyRef, computed, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, Router } from '@angular/router';
import { finalize, forkJoin } from 'rxjs';
import { AuthService } from '@core/auth/auth.service';
import { API_BASE_URL } from '@core/config/api.config';

type FieldType = 'text' | 'number' | 'date' | 'password' | 'textarea' | 'checkbox';
type Row = Record<string, any>;

interface FieldDef {
  key: string;
  label: string;
  type?: FieldType;
  required?: boolean;
  full?: boolean;
}

interface ColumnDef {
  key: string;
  label: string;
}

interface ResourceDef {
  title: string;
  endpoint: string;
  columns: ColumnDef[];
  fields: FieldDef[];
  readOnly?: boolean;
}

interface ModuleDef {
  key: string;
  title: string;
  subtitle: string;
  resources: string[];
}

const f = (key: string, label: string, type: FieldType = 'text', required = false, full = false): FieldDef =>
  ({ key, label, type, required, full });

const c = (key: string, label: string): ColumnDef => ({ key, label });

const RESOURCES: Record<string, ResourceDef> = {
  'activos-fijos': {
    title: 'Activos fijos',
    endpoint: 'activos-fijos',
    columns: [c('codigo', 'Código'), c('descripcion', 'Descripción'), c('valorAdquisicion', 'Valor de adquisición'), c('fechaAdquisicion', 'Fecha'), c('estadoId', 'Estado'), c('unidadId', 'Unidad')],
    fields: [f('codigo', 'Código del activo', 'text', true), f('descripcion', 'Descripción', 'text', true), f('valorAdquisicion', 'Valor de adquisición', 'number'), f('fechaAdquisicion', 'Fecha de adquisición', 'date'), f('estadoId', 'Código de estado', 'number'), f('unidadId', 'Unidad administrativa'), f('codigoAdt','Código ADI'), f('grupoId','Grupo','number'), f('auxiliarId','Auxiliar','number'), f('oficinaId','Oficina','number'), f('responsableId','Responsable','number'), f('cargo','Cargo'), f('observaciones','Observaciones','textarea'), f('rube','ID bien'), f('organismoId','Organismo financiador','number'), f('convenio','Nro. convenio'), f('depAcuInicial','Depreciación acumulada inicial','number'), f('aprobado','Aprobado','checkbox'), f('depreciar','Depreciar','checkbox'), f('actualizar','Actualizar','checkbox')],
  },
  'auxiliares': {
    title: 'Auxiliares',
    endpoint: 'auxiliares',
    columns: [c('codigo', 'CODIGO'), c('descripcion', 'NOMBRE AUXILIAR')],
    fields: [f('codigo', 'Código', 'text', true), f('descripcion', 'Descripción', 'text', true), f('grupoId', 'ID de grupo', 'number')],
  },
  'bajas': {
    title: 'Bajas de activos',
    endpoint: 'bajas',
    columns: [c('activoId', 'Activo'), c('motivoId', 'Motivo'), c('fecha', 'Fecha'), c('observacion', 'Observación')],
    fields: [f('activoId', 'ID del activo', 'number', true), f('motivoId', 'ID del motivo', 'number', true), f('fecha', 'Fecha de baja', 'date'), f('observacion', 'Observación', 'textarea', false, true)],
  },
  'configuraciones': {
    title: 'Configuraciones',
    endpoint: 'configuraciones',
    columns: [c('entidad', 'Entidad'), c('descEnt', 'Descripción entidad'), c('unidad', 'Unidad'), c('descUni', 'Descripción unidad'), c('usuario', 'Usuario')],
    fields: [f('entidad', 'Código de entidad', 'text', true), f('descEnt', 'Descripción de entidad'), f('unidad', 'Código de unidad', 'text', true), f('descUni', 'Descripción de unidad'), f('usuario', 'Usuario')],
  },
  'cuentas-partidas': {
    title: 'Cuentas y partidas',
    endpoint: 'cuentas-partidas',
    columns: [c('codCont', 'Grupo contable'), c('partida', 'Partida'), c('gestion', 'Gestión')],
    fields: [f('codCont', 'Código contable', 'number', true), f('partida', 'Partida', 'text', true), f('gestion', 'Gestión', 'number', true)],
  },
  'data': {
    title: 'Datos auxiliares del sistema',
    endpoint: 'data',
    columns: [c('data', 'Dato')],
    fields: [f('data', 'Dato', 'textarea', true, true)],
  },
  'departamentos': {
    title: 'Departamentos',
    endpoint: 'departamentos',
    columns: [c('codigo', 'Código'), c('descripcion', 'Descripción'), c('sigla', 'Sigla')],
    fields: [f('codigo', 'Código', 'number', true), f('descripcion', 'Descripción', 'text', true), f('sigla', 'Sigla')],
  },
  'entidades': {
    title: 'Entidades',
    endpoint: 'entidades',
    columns: [c('codigo', 'Código'), c('nombre', 'Nombre')],
    fields: [f('codigo', 'Código', 'text', true), f('nombre', 'Nombre', 'text', true)],
  },
  'estados': {
    title: 'Estados de activos',
    endpoint: 'estados',
    columns: [c('codigo', 'Código'), c('descripcion', 'Descripción')],
    fields: [f('codigo', 'Código', 'text', true), f('descripcion', 'Descripción', 'text', true)],
  },
  'estructuras-entidad': {
    title: 'Estructura de entidad',
    endpoint: 'estructuras-entidad',
    columns: [c('gestion', 'Gestión'), c('sectorEnt', 'Sector'), c('subsecEnt', 'Subsector'), c('desEstruc', 'Descripción'), c('siglaEstru', 'Sigla')],
    fields: [f('gestion', 'Gestión', 'number', true), f('sectorEnt', 'Sector', 'number', true), f('subsecEnt', 'Subsector', 'number', true), f('areaEnt', 'Área', 'number', true), f('subareaEnt', 'Subárea', 'number', true), f('nivelInst', 'Nivel institucional', 'number', true), f('desEstruc', 'Descripción', 'text', true), f('siglaEstru', 'Sigla'), f('apropiable', 'Apropiable')],
  },
  'grupos-contables': {
    title: 'Grupos contables',
    endpoint: 'grupos-contables',
    columns: [c('codigo', 'Código'), c('descripcion', 'Descripción'), c('vidaUtil', 'Vida útil')],
    fields: [f('codigo', 'Código', 'text', true), f('descripcion', 'Descripción', 'text', true), f('vidaUtil', 'Vida útil (años)', 'number'), f('observ', 'Observaciones', 'textarea', false, true), f('depreciar', 'Depreciar', 'checkbox'), f('actualizar', 'Actualizar', 'checkbox')],
  },
  'meses': {
    title: 'Meses',
    endpoint: 'meses',
    columns: [c('numero', 'Número'), c('nombre', 'Nombre')],
    fields: [f('numero', 'Número de mes', 'number', true), f('nombre', 'Nombre', 'text', true)],
  },
  'motivos-baja': {
    title: 'Motivos de baja',
    endpoint: 'motivos-baja',
    columns: [c('codigo', 'Código'), c('descripcion', 'Descripción')],
    fields: [f('codigo', 'Código', 'text', true), f('descripcion', 'Descripción', 'text', true)],
  },
  'objetos-gasto': {
    title: 'Objetos de gasto',
    endpoint: 'objetos-gasto',
    columns: [c('gestion', 'Gestión'), c('partida', 'Partida'), c('descrip', 'Descripción')],
    fields: [f('gestion', 'Gestión', 'number', true), f('partida', 'Partida', 'text', true), f('descrip', 'Descripción', 'text', true)],
  },
  'oficinas': {
    title: 'Oficinas',
    endpoint: 'oficinas',
    columns: [c('codigo', 'Código'), c('nombre', 'Nombre'), c('unidadId', 'Unidad')],
    fields: [f('codigo', 'Código', 'text', true), f('nombre', 'Nombre de oficina', 'text', true), f('unidadId', 'Unidad administrativa'),f('observacion','Observación','textarea'),f('estado','Estado')],
  },
  'org-user': {
    title: 'Usuarios por organización',
    endpoint: 'org-user',
    columns: [c('usuario', 'Usuario'), c('organizacion', 'Organización'), c('rol', 'Rol')],
    fields: [f('usuario', 'Usuario', 'text', true), f('organizacion', 'Organización', 'text', true), f('rol', 'Rol')],
  },
  'organismos-financiadores': {
    title: 'Organismos financiadores',
    endpoint: 'organismos-financiadores',
    columns: [c('codigo', 'Código'), c('nombre', 'Nombre')],
    fields: [f('codigo', 'Código', 'text', true), f('nombre', 'Nombre', 'text', true)],
  },
  'reportes': {
    title: 'Reportes guardados',
    endpoint: 'reportes',
    columns: [c('reportName', 'Nombre del reporte'), c('contents', 'Contenido'), c('modType', 'Módulo'), c('notes', 'Notas')],
    fields: [f('reportName', 'Nombre del reporte', 'text', true), f('contents', 'Contenido / definición'), f('modType', 'Tipo de módulo', 'text', true), f('notes', 'Notas', 'textarea', false, true)],
  },
  'respaldos': {
    title: 'Respaldos de base de datos',
    endpoint: 'respaldos',
    columns: [c('nombre', 'Nombre'), c('fecha', 'Fecha'), c('id', 'Identificador')],
    fields: [f('nombre', 'Nombre del respaldo', 'text', true)],
  },
  'responsables': {
    title: 'Responsables',
    endpoint: 'responsables',
    columns: [c('codigo', 'Cod.'), c('nombre', 'Responsable'), c('cargo', 'Cargo'), c('ci', 'CI'), c('expedido', 'Expedido'), c('estado', 'Estado')],
    fields: [f('codigo', 'Código', 'text', true), f('nombre', 'Nombre completo', 'text', true), f('cargo', 'Cargo'), f('ci', 'Cédula de identidad'), f('oficinaId', 'ID de oficina', 'number'),f('expedido','Expedido'),f('estado','Estado')],
  },
  'revalorizaciones': {
    title: 'Revalorizaciones',
    endpoint: 'revalorizaciones',
    columns: [c('activoId', 'Activo'), c('nuevoValor', 'Nuevo valor'), c('fecha', 'Fecha'), c('motivo', 'Motivo')],
    fields: [f('activoId', 'ID del activo', 'number', true), f('nuevoValor', 'Nuevo valor', 'number', true), f('fecha', 'Fecha', 'date'), f('motivo', 'Motivo', 'textarea', false, true)],
  },
  'transferencias': {
    title: 'Transferencias',
    endpoint: 'transferencias',
    columns: [c('activoId', 'Activo'), c('unidadDestino', 'Unidad destino'), c('fecha', 'Fecha'), c('motivo', 'Motivo')],
    fields: [f('activoId', 'ID del activo', 'number', true), f('unidadDestino', 'Unidad de destino', 'text', true), f('fecha', 'Fecha', 'date'), f('motivo', 'Motivo', 'textarea', false, true)],
  },
  'unidades-admin': {
    title: 'Unidades administrativas',
    endpoint: 'unidades-admin',
    columns: [c('UNIDAD', 'UNIDAD'), c('DESCRIP', 'DESCRIPCION'), c('CIUDAD', 'CIUDAD')],
    fields: [f('ENTIDAD', 'Código de entidad (máx. 4)', 'text', true), f('UNIDAD', 'Código de unidad (máx. 5)', 'text', true), f('DESCRIP', 'Descripción', 'textarea', true), f('CIUDAD', 'Ciudad', 'text', true), f('ESTADOUNI', 'Estado (0 a 9)', 'number', true)],
  },
  'usuarios': {
    title: 'Usuarios del sistema',
    endpoint: 'usuarios',
    columns: [c('usuario', 'Usuario'), c('completo', 'Nombre completo'), c('des', 'Descripción'), c('grupo', 'Grupo'), c('tipo', 'Tipo')],
    fields: [f('usuario', 'Usuario', 'text', true), f('completo', 'Nombre completo', 'text', true), f('des', 'Descripción'), f('psw', 'Contraseña', 'password'), f('tipo', 'Tipo de usuario', 'checkbox'), f('grupo', 'Grupo'), f('usuar', 'Usuario de modificación')],
  },
  'localizacion-bd': {
    title: 'Localización de base de datos',
    endpoint: 'localizacion-bd',
    columns: [c('motor', 'Motor'), c('estado', 'Estado'), c('persistencia', 'Persistencia'), c('url', 'Servicio')],
    fields: [],
    readOnly: true,
  },
  'generar-reportes': {
    title: 'Generación de reportes',
    endpoint: 'generar-reportes',
    columns: [c('recurso', 'Módulo'), c('titulo', 'Título'), c('generadoEn', 'Fecha de generación'), c('registros', 'Registros')],
    fields: [f('recurso', 'Módulo', 'text', true), f('titulo', 'Título', 'text', true), f('observacion', 'Observación', 'textarea', false, true)],
  },
};

const MODULES: ModuleDef[] = [
  { key: 'activos', title: 'Activos fijos', subtitle: 'Registro, consulta y movimientos de bienes institucionales.', resources: ['activos-fijos', 'transferencias', 'revalorizaciones', 'bajas', 'estados', 'meses', 'motivos-baja', 'organismos-financiadores'] },
  { key: 'grupos', title: 'Grupos y auxiliares', subtitle: 'Catálogos contables y clasificación de activos.', resources: ['grupos-contables', 'auxiliares', 'cuentas-partidas', 'objetos-gasto'] },
  { key: 'oficinas', title: 'Oficinas y responsables', subtitle: 'Administración de oficinas, responsables y departamentos.', resources: ['oficinas', 'responsables', 'departamentos'] },
  { key: 'reportes', title: 'Generar reportes', subtitle: 'Consulta de reportes guardados y exportación de resultados.', resources: ['reportes', 'generar-reportes'] },
  { key: 'admin-reportes', title: 'Administración de reportes', subtitle: 'Definiciones de reportes de práctica.', resources: ['reportes'] },
  { key: 'administradores', title: 'Administradores', subtitle: 'Usuarios del sistema y asignaciones por organización.', resources: ['usuarios', 'org-user'] },
  { key: 'respaldos', title: 'Respaldos de base de datos', subtitle: 'Creación, consulta y exportación de respaldos de demostración.', resources: ['respaldos'] },
  { key: 'unidad', title: 'Administrar unidad', subtitle: 'Entidades, unidades administrativas y su estructura.', resources: ['unidades-admin', 'entidades', 'estructuras-entidad', 'configuraciones'] },
  { key: 'localizacion', title: 'Localización BD', subtitle: 'Estado del servicio y datos de conexión de la demostración.', resources: ['localizacion-bd', 'data'] },
];

@Component({
  selector: 'app-home-page',
  imports: [CommonModule, FormsModule],
  templateUrl: './home-page.html',
  styleUrl: './home-page.scss',
})
export class HomePage {
  private readonly http = inject(HttpClient);
  private readonly auth = inject(AuthService);
  protected readonly session = this.auth.session;
  protected readonly assetSearch = signal(false);
  protected readonly assetCatalogs = signal<Record<string,Row[]>>({});
  protected readonly assetCalculationDate = signal('');
  protected loadAssetCatalogs():void {
    const req:Record<string,import('rxjs').Observable<Row[]>>={};
    for(const name of ['grupos-contables','auxiliares','oficinas','responsables','estados','organismos-financiadores','unidades-admin'])req[name]=this.http.get<Row[]>(this.apiBase+'/'+name);
    forkJoin(req).subscribe({next:data=>this.assetCatalogs.set(data),error:e=>{if(this.moduleKey()==='activos')this.errorMessage.set(this.readError(e,'No se pudieron consultar los catálogos.'));}});
  }
  protected assetOptions(resource:string):Row[]{
    const rows=this.assetCatalogs()[resource]??[];
    if(resource==='auxiliares')return this.assetValue('grupoId')?rows.filter(r=>String(r['grupoId'])===this.assetValue('grupoId')).sort((a,b)=>String(a['codigo']??'').localeCompare(String(b['codigo']??''),'es',{numeric:true})):[];
    if(resource==='responsables')return this.assetValue('oficinaId')?rows.filter(r=>String(r['oficinaId'])===this.assetValue('oficinaId')&&r['estado']!=='INACTIVO'):[];
    if(resource==='oficinas')return rows.filter(r=>r['estado']!=='INACTIVO'&&(!this.assetValue('unidadId')||!r['unidadId']||String(r['unidadId'])===this.assetValue('unidadId')));
    return rows;
  }
  protected displayText(value:unknown,key=''):string {
    const raw=String(value??'');
    if(key==='ci'&&/^DEMO-\d+$/.test(raw))return String(Number(raw.slice(5))).padStart(7,'0');
    if(key==='codigo'){
      const asset=/^DEMO-AF-(\d+)$/i.exec(raw);if(asset)return asset[1];
      const m=/^DEMO-(?:G|A|E|F)?(\d+)$/i.exec(raw);if(m)return String(Number(m[1]));
    }
    if(key==='ENTIDAD'&&raw==='DEMO')return '0';
    return raw.replace(/\s*\(DEMO\)/gi,'').replace(/FINANCIADOR DE DEMOSTRACIÓN/gi,'FINANCIADOR DE PRÁCTICA');
  }
  protected displayCode(row:Row|null|undefined):string {return row?this.displayText(row['codigoReporte']??row['codigo']??row['UNIDAD'],'codigo'):'';}
  protected assetOptionLabel(row:Row):string{return this.displayText(row['descripcion']??row['nombre']??row['codigo']??'');}
  protected assetGroup():Row|undefined{return (this.assetCatalogs()['grupos-contables']??[]).find(r=>this.getId(r)===this.assetValue('grupoId'));}
  protected assetGroupFlagKnown(key:string):boolean{return typeof this.assetGroup()?.[key]==='boolean';}
  protected assetMonth():string{const d=new Date(this.assetCalculationDate()+'T12:00:00');return Number.isNaN(d.getTime())?'':d.toLocaleDateString('es-BO',{month:'long'}).toUpperCase();}
  protected assetCheck(key:string):boolean{return (this.inlineAsset?this.formValues()[key]:this.selectedRecord?.[key])===true;}
  protected startNewOrSaveAsset():void {if(this.saving()||this.loading())return;if(this.inlineAsset)this.save();else{this.searchText.set('');this.newRecord();}}
  protected editOrSaveAsset():void {
    if(this.saving()||this.loading())return;
    if(this.inlineAsset)this.save();else if(this.selectedRecord)this.editSelected();else this.newRecord();
  }
  protected newAssetFromSearch():void{this.assetSearch.set(false);this.searchText.set('');this.newRecord();}
  protected assetToday():void {this.assetCalculationDate.set(this.todayString());this.notify('Fecha de consulta actualizada. El cálculo oficial UFV no está disponible en la demostración.');}
  protected assetCalcPart(i:number):string{return this.assetCalculationDate().split('-')[i]??'';}

  protected readonly reportCatalogs = signal<Record<string,Row[]>>({});
  protected readonly reportFilters = signal<Record<string,string>>({});
  protected readonly reportDate = signal(this.todayString());
  protected readonly reportResults = signal<Row[] | null>(null);
  protected readonly adminSection = signal(false);
  protected readonly directory = signal(this.readDirectory());
  protected readonly reportFields = [
    {key:'grupoId',label:'Grupo',resource:'grupos-contables'},
    {key:'auxiliarId',label:'Auxiliar',resource:'auxiliares'},
    {key:'activoId',label:'Activo',resource:'activos-fijos'},
    {key:'oficinaId',label:'Oficina',resource:'oficinas'},
    {key:'responsableId',label:'Responsable',resource:'responsables'}
  ];
  protected todayString(): string {
    const d = new Date(); return String(d.getFullYear())+'-'+String(d.getMonth()+1).padStart(2,'0')+'-'+String(d.getDate()).padStart(2,'0');
  }
  protected reportPart(i:number): string { return this.reportDate().split('-')[i] ?? ''; }
  protected reportMonth(): string { const d = new Date(this.reportDate()+'T12:00:00'); return Number.isNaN(d.getTime()) ? '' : d.toLocaleString('es-BO',{month:'long'}).toUpperCase(); }
  protected readonly reportCatalogLoading=signal(false);
  protected readonly reportGenerating=signal(false);
  protected reportOptions(resource:string):Row[]{
    const f=this.reportFilters(),all=this.reportCatalogs()[resource]??[];
    let rows=all;
    if(resource==='auxiliares'&&f['grupoId'])rows=rows.filter(r=>String(r['grupoId'])===f['grupoId']);
    if(resource==='oficinas'&&f['unidadId'])rows=rows.filter(r=>String(r['unidadId']??'')===f['unidadId']);
    if(resource==='responsables'){
      if(f['oficinaId'])rows=rows.filter(r=>String(r['oficinaId'])===f['oficinaId']);
      else if(f['unidadId']){const ids=new Set(this.reportOptions('oficinas').map(r=>this.getId(r)));rows=rows.filter(r=>ids.has(String(r['oficinaId'])));}
    }
    if(resource==='activos-fijos')rows=rows.filter(r=>['unidadId','grupoId','auxiliarId','oficinaId','responsableId'].every(k=>!f[k]||String(r[k]??'')===f[k]));
    return [...rows].sort((a,b)=>this.reportOptionName(a).localeCompare(this.reportOptionName(b),'es',{numeric:true}));
  }
  protected reportOptionName(row:Row):string{return this.displayText(row['DESCRIP']??row['descripcion']??row['nombre']??row['codigo']??'');}
  protected reportOptionCode(row:Row):string{return this.displayCode(row);}
  protected reportCode(key:string,resource:string):string{
    const id=this.reportFilters()[key];if(!id)return '0';
    const row=(this.reportCatalogs()[resource]??[]).find(r=>this.getId(r)===id);
    return row?this.reportOptionCode(row):'0';
  }
  protected get reportEntity():string{
    const unit=this.reportFilters()['unidadId'];const row=(this.reportCatalogs()['unidades-admin']??[]).find(r=>String(r['UNIDAD'])===unit);
    return this.displayText(row?.['ENTIDAD']??this.session()?.entidad?.codigo??'0','ENTIDAD');
  }
  protected reportFilter(key:string,value:string):void {
    if(this.reportGenerating())return;
    this.reportFilters.update(old=>{
      const next={...old,[key]:String(value??'')};
      if(key==='unidadId'){next['oficinaId']='';next['responsableId']='';}
      if(key==='grupoId')next['auxiliarId']='';
      if(key==='oficinaId')next['responsableId']='';
      if(['unidadId','grupoId','auxiliarId','oficinaId','responsableId'].includes(key))next['activoId']='';
      return next;
    });
    this.reportResults.set(null);this.dismissMessage();
  }
  protected loadReportCatalogs():void {
    this.reportFilters.set({unidadId:this.session()?.unidad?.codigo??''});this.reportResults.set(null);this.reportCatalogs.set({});this.reportDate.set(this.todayString());
    this.reportCatalogLoading.set(true);
    const requests:Record<string,import('rxjs').Observable<Row[]>>={};
    for(const name of ['unidades-admin','grupos-contables','auxiliares','activos-fijos','oficinas','responsables'])requests[name]=this.http.get<Row[]>(this.apiBase+'/'+name);
    forkJoin(requests).pipe(finalize(()=>this.reportCatalogLoading.set(false))).subscribe({next:data=>{
      if(this.moduleKey()!=='reportes')return;
      this.reportCatalogs.set(data);
      const units=data['unidades-admin']??[];const current=this.reportFilters()['unidadId'];
      if(!units.some(r=>String(r['UNIDAD'])===current))this.reportFilters.update(old=>({...old,unidadId:String((units.find(r=>r['UNIDAD']==='UEEA')??units[0])?.['UNIDAD']??'')}));
    },error:err=>{if(this.moduleKey()==='reportes')this.errorMessage.set(this.readError(err,'No se pudieron cargar los filtros.'));}});
  }
  protected reportName(resource:string,id:unknown):string{
    if(id==null||id==='')return '—';const row=(this.reportCatalogs()[resource]??[]).find(r=>this.getId(r)===String(id));return row?this.reportOptionName(row):String(id);
  }
  protected reportToday():void{this.reportDate.set(this.todayString());this.reportResults.set(null);}
  protected prepareReport():void {
    if(this.reportGenerating()||this.reportCatalogLoading())return;
    this.dismissMessage();const f={...this.reportFilters()}; const from=Number(f['desde']||0), to=Number(f['hasta']||0);
    if(from && to && from>to){this.errorMessage.set('El año inicial no puede ser mayor al año final.');return;}
    if(!Number.isInteger(from)||!Number.isInteger(to)||from<0||to<0||from>9999||to>9999){this.errorMessage.set('Ingrese años válidos.');return;}
    this.reportResults.set(null);
    this.reportGenerating.set(true);
    this.http.get<Row[]>(this.apiBase+'/reportes/activos',{params:f}).pipe(finalize(()=>this.reportGenerating.set(false))).subscribe({next:list=>{
      if(this.moduleKey()!=='reportes')return;
      this.reportResults.set(list);
      if(list.length)this.notify('Reporte generado correctamente. Registros encontrados: '+list.length+'.');else this.errorMessage.set('No se encontraron registros para los criterios seleccionados.');
    },error:e=>this.errorMessage.set(this.readError(e,'No se pudo generar el reporte.'))});
  }
  protected get reportTotal():number{return (this.reportResults()??[]).reduce((sum,row)=>sum+(Number(row['valorAdquisicion'])||0),0);}
  protected exportPreparedReport():void {
    const rows=this.reportResults(); if(!rows)return;
    const lines=[['Código','Descripción','Unidad','Grupo','Auxiliar','Oficina','Responsable','Fecha de incorporación','Costo inicial'].map(c=>this.csvCell(c)).join(';'),...rows.map(row=>[this.displayCode(row),this.displayText(row['descripcion']),row['unidadId'],this.reportName('grupos-contables',row['grupoId']),this.reportName('auxiliares',row['auxiliarId']),this.reportName('oficinas',row['oficinaId']),this.reportName('responsables',row['responsableId']),row['fechaAdquisicion'],row['valorAdquisicion']].map(v=>this.csvCell(v)).join(';')),['TOTAL','','','','','','','',this.reportTotal].map(v=>this.csvCell(v)).join(';')];
    this.download(new Blob(['\uFEFF'+lines.join('\r\n')],{type:'text/csv;charset=utf-8;'}),'reporte-activos.csv');
    this.notify('Archivo CSV preparado. Se inició la descarga.');
  }
  private readDirectory():string {try{return localStorage.getItem('vsiaf-demo-directory')||'C:\\vsiaf\\';}catch{return 'C:\\vsiaf\\';}}
  protected saveDirectory():void {
    const path=this.directory().trim();if(!path){this.errorMessage.set('Ingrese el directorio.');return;}
    if(this.saving())return;this.saving.set(true);this.dismissMessage();
    this.http.put<Row>(this.apiBase+'/localizacion-bd/1',{directorio:path}).pipe(finalize(()=>this.saving.set(false))).subscribe({next:row=>{this.rows.set([row]);this.directory.set(String(row['directorio']));this.notify('Directorio de referencia guardado correctamente.');},error:e=>this.errorMessage.set(this.readError(e,'No se pudo guardar el directorio.'))});
  }
  protected chooseDirectory(event:Event):void {const files=(event.target as HTMLInputElement).files;const path=files?.[0]?.webkitRelativePath;if(path)this.directory.set(path.split('/')[0]);}

  protected get inlineAsset(): boolean { return this.moduleKey() === 'activos' && this.activeResource() === 'activos-fijos' && this.formOpen(); }
  protected assetValue(key: string): string {
    if(key==='vidaUtil'){const life=this.assetGroup()?.['vidaUtil'];return life==null?'':Number(life).toFixed(2);}
    const raw = this.inlineAsset ? this.formValues()[key] : this.selectedRecord?.[key];
    return raw == null ? '' : this.displayText(raw,key);
  }
  protected assetCanEdit(key: string): boolean { return this.inlineAsset && !this.saving() && !this.confirmation() && this.currentResource.fields.some(field => field.key === key); }
  protected assetType(key: string): string { return this.currentResource.fields.find(field => field.key === key)?.type ?? 'text'; }
  protected assetChange(key: string, value: string): void {
    if (!this.assetCanEdit(key)) return;
    if(this.errorMessage() && ((key==='codigo' && this.errorMessage()==='El codigo no puede quedar vacio') || (key==='descripcion' && this.errorMessage()==='El activo debe tener necesariamente una descripción.')) && String(value).trim())this.dismissMessage();
    this.setField(key, this.assetType(key) === 'number' ? (value === '' ? null : Number(value)) : value);
    if(key==='grupoId'){
      this.setField('auxiliarId',null);
      const group=this.assetGroup();
      this.setField('depreciar',group?.['depreciar']===true);
      this.setField('actualizar',group?.['actualizar']===true);
    }
    if(key==='oficinaId'){this.setField('responsableId',null);this.setField('cargo','');}
    if(key==='responsableId'){const row=this.assetOptions('responsables').find(r=>this.getId(r)===String(value));this.setField('cargo',row?.['cargo']??'');}
  }
  protected assetDatePart(part: number): string {
    const date = this.assetValue('fechaAdquisicion').split('-');
    return date.length === 3 ? date[part] : '';
  }
  protected get fillerRows(): number[] {
    const minimum = this.moduleKey() === 'grupos' ? 7 : this.moduleKey() === 'oficinas' ? 11 : this.moduleKey() === 'unidad' ? 8 : 0;
    return Array.from({length: Math.max(0, minimum - this.displayRows.length)}, (_, i) => i);
  }
  protected get referenceCatalog(): boolean { return this.moduleKey() === 'grupos' || this.moduleKey() === 'oficinas'; }
  protected readonly assetGeneral = [
    ['CODIGO','codigo'], ['CODIGO ADT','codigoAdt'], ['INCORPORACION','fechaAdquisicion'], ['INDICE UFV','indiceUfv'],
    ['DESCRIPCION','descripcion'], ['GRUPO','grupoId'], ['AUXILIAR','auxiliarId'], ['OFICINA','oficinaId'],
    ['RESPONSABLE','responsableId'], ['CARGO','cargo'], ['ESTADO ACTIVO','estadoId'], ['OBSERVACIONES','observaciones'],
    ['RUBE','rube'], ['ORG. FINANCIADOR','organismoId'], ['NRO CONVENIO','convenio']
  ];
  protected readonly assetFinance = [
    ['COSTO INICIAL','valorAdquisicion'], ['DEP ACU INICIAL','depAcuInicial'], ['FACTOR ACTUAL','factorActual'],
    ['VALOR ACTUAL','valorActual'], ['VIDA','vidaUtil'], ['% DEPRECIA.','porcentajeDepreciacion'],
    ['DEP. GESTION','depGestion'], ['DEP. ACUMULADA','depAcumulada'], ['VALOR NETO','valorNeto'],
    ['CALCULADOS A','calculadoA'], ['UFV','ufv']
  ];
  protected readonly catalogRows = signal<Row[]>([]);
  protected readonly catalogId = signal('');
  protected get catalogRecord(): Row | undefined { return this.catalogRows().find(row => this.getId(row) === this.catalogId()); }
  protected loadCatalog(key: 'grupos-contables' | 'oficinas', preferred = ''): void {
    const previous = preferred || this.catalogId();
    this.catalogRows.set([]); this.catalogId.set('');
    this.http.get<Row[]>(this.apiBase + '/' + key).subscribe({next: rows => {
      if ((key === 'grupos-contables' && this.moduleKey() !== 'grupos') || (key === 'oficinas' && this.moduleKey() !== 'oficinas')) return;
      const unit=this.session()?.unidad?.codigo;this.catalogRows.set(Array.isArray(rows) ? (key==='oficinas'&&unit?rows.filter(r=>String(r['unidadId']??'')===unit):rows) : []);
      this.catalogId.set(this.catalogRows().some(row=>this.getId(row)===previous) ? previous : (this.catalogRows().length ? this.getId(this.catalogRows()[0]) : ''));
      this.selectedId.set(this.displayRows.length ? this.getId(this.displayRows[0]) : null);
    }, error: error => this.errorMessage.set(this.readError(error, 'No se pudo cargar el catálogo.'))});
  }
  protected pickCatalog(id: string): void { if(this.formOpen()||this.saving()||this.confirmation())return;this.catalogId.set(id);this.selectedId.set(this.displayRows.length ? this.getId(this.displayRows[0]) : null); }
  protected deleteCatalog(key:'grupos-contables'|'oficinas'):void {
    const row=this.catalogRecord;if(!row||this.saving()||this.formOpen()||this.confirmation())return;
    const id=this.getId(row);this.ask('¿Está seguro de eliminar '+(key==='oficinas'?'la oficina':'el grupo contable')+' seleccionado?',()=>{
      this.saving.set(true);
      this.http.delete(this.apiBase+'/'+key+'/'+encodeURIComponent(id)).pipe(finalize(()=>this.saving.set(false))).subscribe({next:()=>{this.loadCatalog(key);this.load();this.notify('El registro fue eliminado correctamente.');},error:e=>this.errorMessage.set(this.readError(e,'No se pudo eliminar el registro.'))});
    });
  }
  protected openCatalogEditor(key: string, editing: boolean): void {
    const row = this.catalogRecord;
    if(this.saving() || this.formOpen() || this.confirmation() || (editing&&!row))return;
    this.selectResource(key);
    if (!editing) { this.newRecord(); return; }
    if (!row) return;
    const values: Row = {};
    for (const field of this.currentResource.fields) values[field.key] = row[field.key] ?? (field.type==='checkbox'?false:'');
    this.formValues.set(values);
    this.editingId.set(this.getId(row));
    this.formOpen.set(true);
  }
  protected get inlineAuxiliary():boolean{return this.moduleKey()==='grupos'&&this.activeResource()==='auxiliares'&&this.formOpen();}
  protected get auxiliaryGridRows():Row[]{return this.inlineAuxiliary&&this.editingId()===null?[...this.displayRows,{id:'__new_auxiliary__'}]:this.displayRows;}
  protected auxiliaryIsEditing(row:Row):boolean{return this.inlineAuxiliary&&(this.editingId()===this.getId(row)||(this.editingId()===null&&row['id']==='__new_auxiliary__'));}
  protected get displayRows(): Row[] {
    const key = this.activeResource();
    if (key === 'auxiliares' && this.moduleKey()==='grupos') return this.catalogId()?this.visibleRows().filter(row => String(row['grupoId']) === this.catalogId()).sort((a,b)=>this.auxiliarySequence(a['codigo'])-this.auxiliarySequence(b['codigo'])||String(a['codigo']??'').localeCompare(String(b['codigo']??''),'es',{numeric:true})):[];
    if (key === 'responsables' && this.moduleKey()==='oficinas') return this.catalogId()?this.visibleRows().filter(row => String(row['oficinaId']) === this.catalogId()).sort((a,b)=>String(a['codigo']??'').localeCompare(String(b['codigo']??''),'es',{numeric:true})):[];
    return this.visibleRows();
  }
  private auxiliarySequence(code:unknown):number {
    const match=/^(?:DEMO-A?)?(\d+)$/i.exec(String(code??'').trim());
    const n=match?Number(match[1]):0;return Number.isSafeInteger(n)?n:0;
  }
  protected newAuxiliary(): void {
    if(this.formOpen()||this.saving()||this.confirmation())return;
    if(!this.catalogId()){this.errorMessage.set('Primero cree o seleccione un grupo contable.');return;}
    const nextCode=1+Math.max(0,...this.displayRows.map(r=>this.auxiliarySequence(r['codigo'])));
    if(this.activeResource()!=='auxiliares')this.selectResource('auxiliares');
    this.newRecord();
    this.formValues.update(v=>({...v,grupoId:Number(this.catalogId()),codigo:String(nextCode)}));
  }
  protected get inlineResponsible():boolean{return this.moduleKey()==='oficinas'&&this.activeResource()==='responsables'&&this.formOpen();}
  protected get responsibleGridRows():Row[]{return this.inlineResponsible&&this.editingId()===null?[...this.displayRows,{id:'__new_responsible__'}]:this.displayRows;}
  protected responsibleIsEditing(row:Row):boolean{return this.inlineResponsible&&(this.editingId()===this.getId(row)||(this.editingId()===null&&row['id']==='__new_responsible__'));}
  protected readonly responsibleColumns=['codigo','nombre','cargo','ci','expedido','estado'];
  protected newResponsible(): void {
    if(this.formOpen()||this.saving()||this.confirmation())return;
    if(!this.catalogId()){this.errorMessage.set('Primero cree o seleccione una oficina.');return;}
    const next=1+Math.max(0,...this.displayRows.map(r=>Number(r['codigo'])).filter(Number.isFinite));
    if(this.activeResource()!=='responsables')this.selectResource('responsables');
    this.newRecord();
    this.setField('oficinaId',Number(this.catalogId()));
    this.setField('codigo',String(next));
    this.setField('estado',this.catalogRecord?.['estado']==='INACTIVO'?'INACTIVO':'ACTIVO');
    this.setField('expedido','PTS');
  }
  protected readonly captions: Record<string,string> = { activos:'ADMINISTRACION DE ACTIVOS FIJOS', grupos:'GRUPOS CONTABLES', oficinas:'OFICINA', reportes:'REPORTES A MEDIDA', 'admin-reportes':'ADMINISTRACION DE REPORTES', administradores:'ADMINISTRACION DE RECURSOS', respaldos:'COPIAS DE SEGURIDAD VSIAF', unidad:'ADMINISTRACION UNIDAD ADMINISTRATIVA', localizacion:'LOCALIZACION DE ARCHIVOS' };

  protected selectUnit(): void {
    const row = this.selectedRecord;
    if (!row || this.activeResource() !== 'unidades-admin') return;
    if(this.saving()||this.formOpen())return;
    this.dismissMessage();this.saving.set(true);
    this.http.get<Row>(this.apiBase+'/unidades-admin/'+encodeURIComponent(this.getId(row))+'/seleccionar').pipe(finalize(()=>this.saving.set(false))).subscribe({next:unit=>{this.auth.selectUnit(String(unit['UNIDAD']),String(unit['DESCRIP']??''),String(unit['ENTIDAD']));this.notify('Unidad administrativa seleccionada correctamente.',()=>void this.router.navigateByUrl('/home'));},error:e=>this.errorMessage.set(this.readError(e,'No se pudo seleccionar la unidad.'))});
  }

  protected duplicateAsset(): void {
    if(this.formOpen()||this.saving()||this.confirmation())return;
    const row = this.selectedRecord;
    if (!row) return;
    this.newRecord();
    for (const field of this.currentResource.fields) this.setField(field.key, field.key === 'codigo' ? '' : field.key === 'aprobado' ? false : (row[field.key] ?? ''));
  }

  protected approveAsset():void {
    const row=this.selectedRecord;
    if(!row||this.saving()||this.formOpen()||this.confirmation()||row['aprobado'])return;
    this.ask('¿Desea aprobar el registro del activo fijo seleccionado?',()=>{
      this.saving.set(true);
      const payload:Row={};for(const field of RESOURCES['activos-fijos'].fields)payload[field.key]=row[field.key]??null;
      payload['aprobado']=true;
      this.http.put<Row>(this.apiBase+'/activos-fijos/'+encodeURIComponent(this.getId(row)),payload).pipe(finalize(()=>this.saving.set(false))).subscribe({
        next:saved=>{this.load(false,this.getId(saved));this.notify('Registro del activo aprobado en la demostración.');},
        error:e=>this.errorMessage.set(this.readError(e,'No se pudo aprobar el registro.'))
      });
    });
  }
  protected returnToAssets():void {
    if(this.formOpen()){this.ask('¿Desea volver sin guardar los cambios?',()=>this.selectResource('activos-fijos'));return;}
    this.selectResource('activos-fijos');
  }
  protected transferAsset(): void {
    if(this.formOpen()||this.saving()||this.confirmation())return;
    const row = this.selectedRecord;
    if (!row) return;
    const id = row['id'];
    this.selectResource('transferencias');
    this.newRecord();
    this.setField('activoId', id ?? '');
    this.setField('fecha',this.todayString());
  }

  protected changeStatus(resource:'oficinas'|'responsables',active:boolean):void {
    if(this.formOpen()||this.saving()||this.confirmation())return;
    const row=resource==='oficinas'?this.catalogRecord:this.selectedRecord;
    if(!row){this.errorMessage.set('Seleccione un registro.');return;}
    const label=active?'activar':'inactivar';
    this.ask('¿Desea '+label+' el registro seleccionado?',()=>{this.saving.set(true);this.http.put<Row>(this.apiBase+'/'+resource+'/'+encodeURIComponent(this.getId(row)),{...row,estado:active?'ACTIVO':'INACTIVO'}).pipe(finalize(()=>this.saving.set(false))).subscribe({next:()=>{if(resource==='oficinas')this.loadCatalog('oficinas',this.getId(row));else this.load(false,this.getId(row));this.notify('Registro '+(active?'activado':'inactivado')+' correctamente.');},error:e=>this.errorMessage.set(this.readError(e,'No se pudo cambiar el estado.'))});});
  }
  protected unavailable(label: string): void {
    this.dismissMessage();this.errorMessage.set(label + ': operación no disponible en la demostración académica. No se realizaron cambios.');
  }
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);
  private readonly destroyRef = inject(DestroyRef);
  protected readonly apiBase = inject(API_BASE_URL).replace(/\/+$/, '');

  protected readonly resources = RESOURCES;
  protected readonly modules = MODULES;
  protected readonly moduleKey = signal('');
  protected readonly activeResource = signal('activos-fijos');
  protected readonly rows = signal<Row[]>([]);
  protected readonly selectedId = signal<string | null>(null);
  protected readonly searchText = signal('');
  protected readonly formValues = signal<Row>({});
  protected readonly formOpen = signal(false);
  protected readonly editingId = signal<string | null>(null);
  protected readonly loading = signal(false);
  protected readonly saving = signal(false);
  protected readonly errorMessage = signal('');
  protected readonly successMessage = signal('');
  protected readonly confirmation = signal<{ text: string; action: () => void } | null>(null);
  protected readonly afterMessage = signal<(() => void) | null>(null);
  protected notify(text:string, after?:()=>void):void {this.errorMessage.set('');this.successMessage.set(text);this.afterMessage.set(after ?? null);}
  protected ask(text:string,action:()=>void):void {this.dismissMessage();this.confirmation.set({text,action});}
  protected acknowledgeMessage():void {const after=this.afterMessage();this.dismissMessage();after?.();}

  protected dismissMessage(): void {
    this.errorMessage.set('');
    this.successMessage.set('');
    this.afterMessage.set(null);
  }

  protected confirmAction(): void {
    const dialog = this.confirmation();
    this.confirmation.set(null);
    dialog?.action();
  }

  protected cancelAction(): void {
    this.confirmation.set(null);
    this.notify('Operación cancelada. No se realizaron cambios.');
  }

  protected requestCloseForm(): void {
    if(this.saving()||!this.formOpen())return;
    this.confirmation.set(null);this.dismissMessage();this.closeForm();this.formValues.set({});
    if(this.activeResource()==='grupos-contables'&&this.moduleKey()==='grupos')this.selectResource('auxiliares');
    else if(this.activeResource()==='oficinas'&&this.moduleKey()==='oficinas')this.selectResource('responsables');
    else if(this.activeResource()==='transferencias'&&this.moduleKey()==='activos')this.selectResource('activos-fijos');
  }

  protected readonly visibleRows = computed(() => {
    const query = this.searchText().trim().toLocaleLowerCase();
    const columns = this.currentResource.columns;
    const unit=this.session()?.unidad?.codigo;const rows=this.activeResource()==='activos-fijos'&&unit?this.rows().filter(r=>String(r['unidadId']??'')===unit):this.rows();
    if (!query) return rows;
    return rows.filter((row) =>
      columns.some((column) => this.formatValue(row[column.key], column.key).toLocaleLowerCase().includes(query)),
    );
  });

  constructor() {
    this.route.queryParamMap.pipe(takeUntilDestroyed(this.destroyRef)).subscribe((params) => {
      const module = MODULES.find(item => item.key === params.get('module'));
      this.moduleKey.set(module?.key ?? '');
      if (module) {
        if (module.key === 'grupos') { this.loadCatalog('grupos-contables'); this.selectResource('auxiliares'); }
        else if (module.key === 'oficinas') { this.loadCatalog('oficinas'); this.selectResource('responsables'); }
        else if (module.key === 'reportes') { this.selectResource(module.resources[0]); this.loadReportCatalogs(); }
        else { this.adminSection.set(false); this.selectResource(module.resources[0]); }
      } else {
        this.closeForm();
        this.dismissMessage();
        this.confirmation.set(null);
        this.rows.set([]);
        this.selectedId.set(null);
      }
    });
  }

  protected closeModule(): void {
    if(this.saving()||this.confirmation()||this.reportGenerating())return;
    if(this.formOpen()||this.backupCreating()){this.dismissMessage();this.errorMessage.set('Guarde o cancele la operación antes de salir.');return;}
    this.dismissMessage();this.assetSearch.set(false);this.closeForm();this.backupCreating.set(false);void this.router.navigateByUrl('/home');
  }

  protected get currentModule(): ModuleDef {
    return MODULES.find((item) => item.key === this.moduleKey()) ?? MODULES[0];
  }

  protected get currentResource(): ResourceDef {
    return RESOURCES[this.activeResource()] ?? RESOURCES['activos-fijos'];
  }

  protected get selectedRecord(): Row | null {
    const id = this.selectedId();
    return id === null ? null : this.displayRows.find((row) => this.getId(row) === id) ?? null;
  }

  protected get selectedIndex(): number {
    const id = this.selectedId();
    return id === null ? -1 : this.visibleRows().findIndex((row) => this.getId(row) === id);
  }

  protected selectResource(key: string): void {
    if (!RESOURCES[key]) return;
    this.assetSearch.set(false);
    this.backupCreating.set(false);
    this.rows.set([]);
    this.activeResource.set(key);
    this.selectedId.set(null);
    this.searchText.set('');
    this.formOpen.set(false);
    this.editingId.set(null);
    this.errorMessage.set('');
    this.successMessage.set('');
    this.confirmation.set(null);
    this.load();
    if(key==='activos-fijos'){this.loadAssetCatalogs();this.assetCalculationDate.set(this.todayString());}
  }

  protected searchRecords():void {this.load(true);}
  protected finishSearch(accepted:boolean):void {this.assetSearch.set(false);if(!accepted){this.searchText.set('');this.notify('Búsqueda cancelada.');}else this.notify('Registro seleccionado correctamente.');}
  protected load(announce = false, preferred?:string): void {
    const def = this.currentResource;
    this.loading.set(true);
    this.errorMessage.set('');
    this.http.get<Row[]>(`${this.apiBase}/${def.endpoint}`).pipe(
      finalize(() => this.loading.set(false)),
    ).subscribe({
      next: (data) => {
        if (this.activeResource() !== def.endpoint || !this.moduleKey()) return;
        this.rows.set(Array.isArray(data) ? data : []);
        if(def.endpoint==='localizacion-bd'&&data?.[0]?.['directorio'])this.directory.set(String(data[0]['directorio']));
        const selected=preferred??this.selectedId();
        const found=this.displayRows.find(row=>this.getId(row)===selected)??this.displayRows[0];
        this.selectedId.set(found?this.getId(found):null);
        if(announce){const count=this.displayRows.length; if(count)this.notify('Búsqueda finalizada. Registros encontrados: '+count+'.');else this.errorMessage.set('No se encontraron registros con el criterio indicado.');}
      },
      error: (error) => {
        if (this.activeResource() !== def.endpoint || !this.moduleKey()) return;
        this.rows.set([]);
        this.errorMessage.set(this.readError(error, `No se pudo consultar ${def.title}.`));
      },
    });
  }

  protected selectRow(row: Row): void {
    if(this.formOpen()||this.saving()||this.confirmation())return;
    this.selectedId.set(this.getId(row));
  }

  protected newRecord(): void {
    if (this.currentResource.readOnly || this.saving() || this.formOpen() || this.confirmation()) return;
    const initial: Row = {};
    for (const field of this.currentResource.fields) initial[field.key] = field.type === 'checkbox' ? false : '';
    if(this.activeResource()==='activos-fijos'){initial['unidadId']=this.session()?.unidad?.codigo ?? '';initial['fechaAdquisicion']=this.todayString();initial['valorAdquisicion']=0;initial['depAcuInicial']=0;}
    if(['oficinas','responsables'].includes(this.activeResource()))initial['estado']='ACTIVO';
    if(this.activeResource()==='oficinas'){initial['unidadId']=this.session()?.unidad?.codigo??'';initial['codigo']=String(1+Math.max(0,...this.catalogRows().map(r=>Number(r['codigo'])).filter(Number.isFinite)));}
    if (this.activeResource() === 'unidades-admin') { initial['ENTIDAD'] = this.session()?.entidad?.codigo ?? '0'; initial['ESTADOUNI'] = 1; }
    this.formValues.set(initial);
    this.editingId.set(null);
    this.formOpen.set(true);
    this.errorMessage.set('');
    this.successMessage.set('');
  }

  protected editSelected(): void {
    const row = this.selectedRecord;
    if (!row || this.currentResource.readOnly || this.saving() || this.formOpen() || this.confirmation()) {if(!this.formOpen())this.errorMessage.set('Seleccione un registro que pueda modificar.');return;}
    const values: Row = {};
    for (const field of this.currentResource.fields) {
      values[field.key] = field.key === 'psw' ? '' : (row[field.key] ?? (field.type === 'checkbox' ? false : ''));
    }
    this.formValues.set(values);
    this.editingId.set(this.getId(row));
    this.formOpen.set(true);
    this.errorMessage.set('');
  }

  protected setField(key: string, value: unknown): void {
    if(!this.formOpen()||this.saving()||this.confirmation()||!this.currentResource.fields.some(f=>f.key===key))return;
    if(this.activeResource()==='auxiliares'&&key!=='descripcion')return;
    this.formValues.update((current) => ({ ...current, [key]: value }));
  }

  protected closeForm(): void {
    this.formOpen.set(false);
    this.editingId.set(null);
  }

  protected save(): void {
    if(this.saving()||!this.formOpen()||this.confirmation())return;
    const def = this.currentResource;
    if (def.readOnly) return;
    const payload: Row = { ...this.formValues() };
    for(const field of def.fields)if(field.type==='number'&&payload[field.key]==='')payload[field.key]=null;
    for(const field of def.fields){if(field.type==='number'&&payload[field.key]!=null&&(!Number.isFinite(Number(payload[field.key])))){this.errorMessage.set('Valor numérico inválido: '+field.label);return;}if(typeof payload[field.key]==='string'&&field.type!=='password')payload[field.key]=payload[field.key].trim();}
    if (this.activeResource() === 'usuarios' && !payload['psw']) delete payload['psw'];
    if(this.activeResource()==='activos-fijos'&&!String(payload['codigo']??'').trim()){
      this.dismissMessage();this.errorMessage.set('El codigo no puede quedar vacio');return;
    }
    if(this.activeResource()==='activos-fijos'&&!String(payload['descripcion']??'').trim()){
      this.dismissMessage();this.errorMessage.set('El activo debe tener necesariamente una descripción.');return;
    }
    const missing = def.fields.find(field => field.required && (payload[field.key] === null || payload[field.key] === undefined || String(payload[field.key]).trim() === ''));
    if (missing) {
      this.errorMessage.set(`Debe ingresar el campo: ${missing.label}.`);
      return;
    }
    const id = this.editingId();
    const key = this.activeResource();
    if(key==='activos-fijos'&&payload['valorAdquisicion']!=null&&Number(payload['valorAdquisicion'])<0){this.errorMessage.set('El costo inicial no puede ser negativo.');return;}
    this.dismissMessage();this.persistRecord(def,payload,id,key);
  }

  private persistRecord(def:ResourceDef,payload:Row,id:string|null,key:string):void {
    if(this.saving())return;
    const url = `${this.apiBase}/${def.endpoint}${id === null ? '' : `/${encodeURIComponent(id)}`}`;
    this.saving.set(true);
    this.errorMessage.set('');
    const isTransfer=key==='transferencias'&&id===null&&this.moduleKey()==='activos';
    const request = isTransfer
      ? this.http.post<Row>(this.apiBase+'/activos-fijos/'+encodeURIComponent(String(payload['activoId']))+'/transferir',{unidadDestino:payload['unidadDestino'],fecha:payload['fecha'],motivo:payload['motivo']})
      : id === null ? this.http.post<Row>(url, payload) : this.http.put<Row>(url, payload);
    request.pipe(finalize(() => this.saving.set(false))).subscribe({
      next: (saved) => {
        if(key==='unidades-admin'){
          const unit=String(saved['UNIDAD']??payload['UNIDAD']);
          if(this.session()?.unidad?.codigo===unit)this.auth.selectUnit(unit,String(saved['DESCRIP']??payload['DESCRIP']),String(saved['ENTIDAD']??payload['ENTIDAD']));
          this.load(false,this.getId(saved));
          this.notify(id===null?'Los datos fueron ingresados correctamente':'Los datos fueron modificados correctamente',()=>this.closeForm());return;
        }
        this.closeForm();
        const message=isTransfer?'El activo fue transferido correctamente.':id===null?'Los datos fueron ingresados correctamente.':'Los datos fueron modificados correctamente.';
        if (key === 'grupos-contables') { this.selectResource('auxiliares');this.loadCatalog('grupos-contables',this.getId(saved)); }
        else if (key === 'oficinas') { this.selectResource('responsables');this.loadCatalog('oficinas',this.getId(saved)); }
        else if(key==='transferencias'&&this.moduleKey()==='activos'){this.selectResource('activos-fijos');if(isTransfer)this.load(false,this.getId(saved));}
        else {if(key==='activos-fijos')this.searchText.set('');const savedId=this.getId(saved);this.rows.update(rows=>[...rows.filter(row=>this.getId(row)!==savedId),saved]);this.selectedId.set(savedId);this.load(false,savedId);}
        this.notify(message);
      },
      error: (error) => this.errorMessage.set(this.readError(error, 'No se pudo guardar el registro.')),
    });
  }

  protected deleteSelected(): void {
    const row = this.selectedRecord;
    if (!row || this.currentResource.readOnly || this.saving() || this.formOpen() || this.confirmation()) return;
    const id = this.getId(row);
    const endpoint = this.currentResource.endpoint;
    if(endpoint==='unidades-admin'&&String(row['UNIDAD'])===this.session()?.unidad?.codigo){this.errorMessage.set('No puede eliminar la unidad seleccionada. Seleccione otra unidad primero.');return;}
    this.ask(endpoint==='respaldos' ? '¿Está seguro de borrar el respaldo seleccionado?' : '¿Está seguro de eliminar el registro seleccionado?',()=>this.deleteRecord(endpoint,id));
  }

  private deleteRecord(endpoint: string, id: string): void {
    this.dismissMessage();
    if(this.saving())return;
    this.saving.set(true);
    this.http.delete(`${this.apiBase}/${endpoint}/${encodeURIComponent(id)}`).pipe(finalize(()=>this.saving.set(false))).subscribe({
      next: () => {
        this.rows.update(rows=>rows.filter(row=>this.getId(row)!==id));this.selectedId.set(this.displayRows[0]?this.getId(this.displayRows[0]):null);
        this.load();this.notify(endpoint==='respaldos' ? 'El respaldo fue borrado correctamente.' : 'El registro fue eliminado correctamente.');
      },
      error: (error) => this.errorMessage.set(this.readError(error, 'No se pudo eliminar el registro.')),
    });
  }

  protected moveSelection(direction: 'first' | 'previous' | 'next' | 'last'): void {
    if(this.formOpen()||this.saving()||this.confirmation())return;
    const list = this.visibleRows();
    if (!list.length) return;
    let index = this.selectedIndex;
    if (direction === 'first') index = 0;
    else if (direction === 'last') index = list.length - 1;
    else if (direction === 'previous') index = Math.max(0, index <= 0 ? 0 : index - 1);
    else index = Math.min(list.length - 1, index < 0 ? 0 : index + 1);
    this.selectRow(list[index]);
  }

  protected readonly backupDescription = signal('');
  protected readonly backupCreating = signal(false);
  protected backupDate(part: 'date' | 'time'): string {
    const value = this.selectedRecord?.['fecha'];
    if (!value) return part === 'date' ? '/ /' : '';
    const date = new Date(String(value));
    if (Number.isNaN(date.getTime())) return '';
    return part === 'date' ? date.toLocaleDateString('es-BO') : date.toLocaleTimeString('es-BO', {hour:'2-digit',minute:'2-digit'});
  }
  protected requestBackup(): void {
    this.backupDescription.set('');
    this.backupCreating.set(true);
  }
  protected cancelBackup():void {if(this.saving())return;this.ask('¿Desea cancelar la creación del respaldo?',()=>{this.backupCreating.set(false);this.notify('Creación del respaldo cancelada.');});}
  protected createBackup(): void {
    if (this.saving()) return;
    this.ask('¿Desea realizar una copia de seguridad de los datos de prueba?',()=>this.persistBackup());
  }
  private persistBackup():void {
    if (this.saving()) return;
    const name = this.backupDescription().trim() || `Respaldo ${new Date().toLocaleString()}`;
    this.saving.set(true);
    this.http.post<Row>(`${this.apiBase}/respaldos/respaldar`, { nombre: name, usuario:this.session()?.usuario??'demo' }).pipe(finalize(() => this.saving.set(false))).subscribe({
      next: (saved) => {
        this.backupCreating.set(false);
        this.load(false,this.getId(saved));
        this.notify('La copia de seguridad de los datos de prueba fue creada correctamente.');
      },
      error: (error) => this.errorMessage.set(this.readError(error, 'No se pudo crear el respaldo.')),
    });
  }

  protected exportBackup(): void {
    const row = this.selectedRecord;
    if (!row) return;
    const id = this.getId(row);
    this.ask('¿Desea copiar el respaldo seleccionado?',()=>this.http.post(`${this.apiBase}/respaldos/${encodeURIComponent(id)}/copiar-a`, {}).subscribe({
      next: (data) => {this.downloadJson(data, `respaldo-${id}.json`);this.notify('Copia de seguridad preparada. Se inició la descarga.');},
      error: (error) => this.errorMessage.set(this.readError(error, 'No se pudo exportar el respaldo.')),
    }));
  }

  protected generateReport(): void {
    const resource = this.activeResource();
    const title = this.currentResource.title;
    this.http.post(`${this.apiBase}/generar-reportes`, {
      recurso: resource,
      titulo: title,
      generadoEn: new Date().toISOString(),
      registros: this.visibleRows().length,
    }).subscribe({
      next: () => {
        this.successMessage.set('Informe generado y exportado.');
        this.exportCsv();
      },
      error: (error) => this.errorMessage.set(this.readError(error, 'No se pudo registrar la generación del informe.')),
    });
  }

  protected exportCsv(): void {
    const columns = this.currentResource.columns;
    const data = this.visibleRows();
    const lines = [
      columns.map((column) => this.csvCell(column.label)).join(';'),
      ...data.map((row) => columns.map((column) => this.csvCell(this.formatValue(row[column.key], column.key))).join(';')),
    ];
    this.download(new Blob(['\uFEFF' + lines.join('\r\n')], { type: 'text/csv;charset=utf-8;' }), `${this.activeResource()}-${new Date().toISOString().slice(0, 10)}.csv`);
  }

  protected printTable(): void {
    this.ask('¿Desea abrir la ventana de impresión?',()=>window.print());
  }

  protected getId(row: Row): string {
    if (row['id'] !== undefined && row['id'] !== null) return String(row['id']);
    if (row['archivo']) return String(row['archivo']);
    if (row['usuario']) return String(row['usuario']);
    if (row['ENTIDAD'] !== undefined && row['UNIDAD'] !== undefined) return `${row['ENTIDAD']}~${row['UNIDAD']}`;
    return '';
  }

  protected formatValue(value: unknown, key = ''): string {
    if (value === null || value === undefined || value === '') return '—';
    if (key === 'psw') return '••••••';
    if (typeof value === 'boolean') return value ? 'Sí' : 'No';
    if (typeof value === 'object') return JSON.stringify(value);
    return this.displayText(value,key);
  }

  protected isSelected(row: Row): boolean {
    return this.selectedId() === this.getId(row);
  }

  private csvCell(value: unknown): string {
    const text = String(value ?? '').replace(/"/g, '""');
    return `"${text}"`;
  }

  private downloadJson(data: unknown, filename: string): void {
    this.download(new Blob([JSON.stringify(data, null, 2)], { type: 'application/json' }), filename);
  }

  private download(blob: Blob, filename: string): void {
    const url = URL.createObjectURL(blob);
    const anchor = document.createElement('a');
    anchor.href = url;
    anchor.download = filename;
    anchor.click();
    URL.revokeObjectURL(url);
  }

  private readError(error: any, fallback: string): string {
    if(error?.status===0)return 'No se pudo establecer conexión con el servidor. Verifique su conexión e intente nuevamente.';
    if(error?.status===401||error?.status===403)return 'Sesión vencida. Identifíquese nuevamente y pulse el botón de la operación. Los cambios pendientes no se han guardado.';
    if(['El codigo no puede quedar vacio','El activo debe tener necesariamente una descripción.'].includes(error?.error?.mensaje))return error.error.mensaje;
    const fields=error?.error?.campos;
    if(fields && typeof fields==='object')return fallback+' '+Object.entries(fields).map(([key,value])=>key+': '+value).join('; ');
    const detail=error?.error?.mensaje || error?.error?.message || error?.error?.error;
    return detail && typeof detail==='string' ? (this.moduleKey()==='activos'?detail:fallback+' '+detail) : fallback+(error?.status ? ' (HTTP '+error.status+').' : '');
  }
}
