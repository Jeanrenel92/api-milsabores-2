package cl.duoc.api_milsabores.common.validation;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Regiones y comunas de Chile (igual al frontend). */
public final class RegionesChile {

    private static final Map<String, List<String>> REGIONES = crear();

    private RegionesChile() {
    }

    public static Map<String, List<String>> todas() {
        return REGIONES;
    }

    public static boolean comunaPerteneceARegion(String region, String comuna) {
        List<String> comunas = REGIONES.get(region);
        return comunas != null && comunas.contains(comuna);
    }

    private static Map<String, List<String>> crear() {
        Map<String, List<String>> m = new LinkedHashMap<>();
        m.put("Región de Arica y Parinacota", List.of("Arica", "Camarones", "General Lagos", "Putre"));
        m.put("Región de Tarapacá", List.of("Iquique", "Alto Hospicio", "Pozo Almonte", "Pica", "Huara", "Camiña", "Colchane"));
        m.put("Región de Antofagasta", List.of("Antofagasta", "Calama", "Tocopilla", "Mejillones", "Taltal", "Sierra Gorda", "San Pedro de Atacama", "María Elena", "Ollagüe"));
        m.put("Región de Atacama", List.of("Copiapó", "Caldera", "Tierra Amarilla", "Chañaral", "Diego de Almagro", "Vallenar", "Freirina", "Huasco", "Alto del Carmen"));
        m.put("Región de Coquimbo", List.of("La Serena", "Coquimbo", "Andacollo", "La Higuera", "Paihuano", "Vicuña", "Ovalle", "Combarbalá", "Monte Patria", "Punitaqui", "Río Hurtado", "Illapel", "Canela", "Los Vilos", "Salamanca"));
        m.put("Región de Valparaíso", List.of("Valparaíso", "Viña del Mar", "Concón", "Quilpué", "Villa Alemana", "Quillota", "La Cruz", "Calera", "Nogales", "Hijuelas", "San Antonio", "Santo Domingo", "Cartagena", "El Tabo", "El Quisco", "Algarrobo", "San Felipe", "Llaillay", "Catemu", "Santa María", "Panquehue", "Putaendo", "Los Andes", "San Esteban", "Calle Larga", "Rinconada", "La Ligua", "Cabildo", "Zapallar", "Papudo", "Petorca", "Limache", "Olmué", "Casablanca", "Puchuncaví", "Quintero", "Isla de Pascua", "Juan Fernández"));
        m.put("Región Metropolitana de Santiago", List.of("Santiago", "Cerrillos", "Cerro Navia", "Conchalí", "El Bosque", "Estación Central", "Huechuraba", "Independencia", "La Cisterna", "La Florida", "La Granja", "La Pintana", "La Reina", "Las Condes", "Lo Barnechea", "Lo Espejo", "Lo Prado", "Macul", "Maipú", "Ñuñoa", "Pedro Aguirre Cerda", "Peñalolén", "Providencia", "Pudahuel", "Quilicura", "Quinta Normal", "Recoleta", "Renca", "San Joaquín", "San Miguel", "San Ramón", "Vitacura", "Puente Alto", "Pirque", "San José de Maipo", "San Bernardo", "Calera de Tango", "Buin", "Paine", "Melipilla", "Alhué", "Curacaví", "María Pinto", "San Pedro", "Talagante", "El Monte", "Isla de Maipo", "Padre Hurtado", "Peñaflor", "Colina", "Lampa", "Tiltil"));
        m.put("Región del Libertador General Bernardo O'Higgins", List.of("Rancagua", "Machalí", "Graneros", "Mostazal", "Doñihue", "Coltauco", "Olivar", "Quinta de Tilcoco", "Coinco", "Malloa", "Rengo", "Requínoa", "San Vicente", "Pichidegua", "Peumo", "Las Cabras", "San Fernando", "Chimbarongo", "Placilla", "Nancagua", "Chépica", "Santa Cruz", "Lolol", "Pumanque", "Palmilla", "Peralillo", "Navidad", "Litueche", "La Estrella", "Pichilemu", "Marchigüe", "Paredones"));
        m.put("Región del Maule", List.of("Talca", "Pelarco", "Río Claro", "San Clemente", "Maule", "San Rafael", "Empedrado", "Pencahue", "Constitución", "Curepto", "Curicó", "Teno", "Romeral", "Molina", "Sagrada Familia", "Hualañé", "Licantén", "Vichuquén", "Rauco", "Linares", "Yerbas Buenas", "Colbún", "Longaví", "Parral", "Retiro", "Villa Alegre", "San Javier", "Cauquenes", "Chanco", "Pelluhue"));
        m.put("Región de Ñuble", List.of("Chillán", "Chillán Viejo", "Quirihue", "Cobquecura", "Coelemu", "Ninhue", "Portezuelo", "Ránquil", "Treguaco", "San Carlos", "Coihueco", "San Nicolás", "San Fabián", "San Ignacio", "Bulnes", "El Carmen", "Pemuco", "Pinto", "Quillón", "Yungay"));
        m.put("Región del Biobío", List.of("Concepción", "Coronel", "Chiguayante", "Florida", "Hualpén", "Hualqui", "Lota", "Penco", "San Pedro de la Paz", "Santa Juana", "Talcahuano", "Tomé", "Los Ángeles", "Antuco", "Cabrero", "Laja", "Mulchén", "Nacimiento", "Negrete", "Quilaco", "Quilleco", "San Rosendo", "Santa Bárbara", "Tucapel", "Yumbel", "Alto Biobío", "Lebu", "Arauco", "Cañete", "Contulmo", "Curanilahue", "Los Álamos", "Tirúa"));
        m.put("Región de La Araucanía", List.of("Temuco", "Carahue", "Cunco", "Curarrehue", "Freire", "Galvarino", "Gorbea", "Lautaro", "Loncoche", "Melipeuco", "Nueva Imperial", "Padre Las Casas", "Perquenco", "Pitrufquén", "Pucón", "Saavedra", "Teodoro Schmidt", "Toltén", "Vilcún", "Villarrica", "Cholchol", "Angol", "Collipulli", "Curacautín", "Ercilla", "Lonquimay", "Los Sauces", "Lumaco", "Purén", "Renaico", "Traiguén", "Victoria"));
        m.put("Región de Los Ríos", List.of("Valdivia", "Corral", "Lanco", "Los Lagos", "Máfil", "Mariquina", "Paillaco", "Panguipulli", "La Unión", "Futrono", "Lago Ranco", "Río Bueno"));
        m.put("Región de Los Lagos", List.of("Puerto Montt", "Calbuco", "Cochamó", "Fresia", "Frutillar", "Los Muermos", "Llanquihue", "Maullín", "Puerto Varas", "Castro", "Ancud", "Chonchi", "Curaco de Vélez", "Dalcahue", "Puqueldón", "Queilén", "Quellón", "Quemchi", "Quinchao", "Osorno", "Puerto Octay", "Purranque", "Puyehue", "Río Negro", "San Juan de la Costa", "San Pablo", "Chaitén", "Futaleufú", "Hualaihué", "Palena"));
        m.put("Región de Aysén del General Carlos Ibáñez del Campo", List.of("Coyhaique", "Lago Verde", "Aysén", "Cisnes", "Guaitecas", "Cochrane", "O'Higgins", "Tortel", "Chile Chico", "Río Ibáñez"));
        m.put("Región de Magallanes y de la Antártica Chilena", List.of("Punta Arenas", "Laguna Blanca", "Río Verde", "San Gregorio", "Cabo de Hornos", "Antártica", "Porvenir", "Primavera", "Timaukel", "Natales", "Torres del Paine"));
        return Collections.unmodifiableMap(m);
    }
}
