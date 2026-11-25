package com.salvaarance.habitat.repositories;

import com.salvaarance.habitat.R;
import com.salvaarance.habitat.model.Vivienda;

import java.util.ArrayList;
import java.util.List;

import io.realm.Realm;
import io.realm.RealmResults;

/**
 * Repositorio de datos de la aplicación.
 * 
 * NOTA PARA EL EXAMEN:
 * - La lista con las viviendas iniciales de prueba (getViviendasIniciales) es proporcionada por el profesor.
 * - Los métodos marcados con [TAREA ALUMNO - REALM BBDD] deben ser implementados por el alumno
 *   realizando las consultas, transacciones e inserciones directamente sobre la base de datos Realm.
 */
public class ViviendaRepository {

    /**
     * Constructor público estándar para instanciar el repositorio.
     * Al crearse, ejecuta el sembrado inicial si la base de datos está vacía.
     */
    private Realm realm;
    public ViviendaRepository() {
        inicializarBaseDatos();
    }

    // =========================================================================
    //  MÉTODOS A IMPLEMENTAR POR EL ALUMNO (INTERACCIÓN DIRECTA CON REALM BBDD)
    // =========================================================================

    /**
     * [TAREA ALUMN@ - REALM BBDD]
     * Inicializa la base de datos Realm realizando un sembrado inicial (seed):
     * - Comprueba si la base de datos Realm está vacía (count == 0).
     * - Si está vacía, obtiene la lista inicial mediante getViviendasIniciales()
     *   e inserta la lista de viviendas en Realm dentro de una transacción (executeTransaction).
     */
    private void inicializarBaseDatos() {
        this.realm = Realm.getDefaultInstance();
        if (realm.where(Vivienda.class).count() == 0) {
            List<Vivienda> iniciales = getViviendasIniciales();
            realm.executeTransaction(r -> r.insert(iniciales));
        }
    }

    /**
     * [TAREA ALUMN@ - REALM BBDD]
     * Consulta y devuelve la lista de todas las viviendas almacenadas en Realm.
     */
    public List<Vivienda> getTodas() {
        return realm.where(Vivienda.class).findAll();
    }

    /**
     * [TAREA ALUMN@ - REALM BBDD]
     * Consulta y devuelve en Realm las viviendas con tipoOperacion igual a "Alquiler".
     */
    public List<Vivienda> getAlquileres() {
        return realm.where(Vivienda.class).equalTo("tipoOperacion", Vivienda.TIPO_ALQUILER).findAll();
    }

    /**
     * [TAREA ALUMN@ - REALM BBDD]
     * Consulta y devuelve en Realm las viviendas con tipoOperacion igual a "Compra".
     */
    public List<Vivienda> getCompras() {
        return realm.where(Vivienda.class).equalTo("tipoOperacion", Vivienda.TIPO_COMPRA).findAll();
    }

    /**
     * [TAREA ALUMN@ - REALM BBDD]
     * Devuelve el precio medio de las viviendas.
     */
    public double getPrecioMedioAlquiler() {
        return realm.where(Vivienda.class).equalTo("tipoOperacion", Vivienda.TIPO_ALQUILER).average("precio");
    }

    public Vivienda getPorId(int id) {
        return realm.where(Vivienda.class).equalTo("id", id).findFirst();
    }

    public void cerrar() {
        realm.close();
    }

    // =========================================================================
    // MÉTODO AUXILIAR PROPORCIONADO
    // =========================================================================

    /**
     * Genera la lista con los inmuebles de prueba iniciales de la aplicación.
     * Método proporcionado por el profesor para el sembrado de la BBDD.
     */
    public List<Vivienda> getViviendasIniciales() {
        List<Vivienda> iniciales = new ArrayList<>();
        int id = 1;

        iniciales.add(new Vivienda(id++, "Estudio Coqueto en el Centro", Vivienda.TIPO_ALQUILER, 650.0, 1, 45,
                "Calle Mayor 12", "Madrid", 40.4168, -3.7038, "600111222", "contacto@inmo.com",
                "Estudio completamente reformado, ideal para estudiantes o jóvenes profesionales.", R.drawable.ic_launcher_foreground));

        iniciales.add(new Vivienda(id++, "Piso Familiar Luminoso", Vivienda.TIPO_ALQUILER, 850.0, 3, 90,
                "Avenida de la Constitución 45", "Valencia", 39.4699, -0.3763, "611222333", "valencia@pisos.es",
                "Piso amplio con 3 dormitorios, terraza y plaza de garaje incluida.", R.drawable.ic_launcher_foreground));

        iniciales.add(new Vivienda(id++, "Ático con Vistas al Mar", Vivienda.TIPO_ALQUILER, 1400.0, 2, 75,
                "Paseo Marítimo 8", "Barcelona", 41.3851, 2.1734, "622333444", "atico@bcn.com",
                "Espectacular ático con terraza de 30m2 y vistas panorámicas. Precio elevado respecto al promedio zona.", R.drawable.ic_launcher_foreground));

        iniciales.add(new Vivienda(id++, "Piso Económico Cerca Universidad", Vivienda.TIPO_ALQUILER, 550.0, 2, 60,
                "Calle Estudiantes 3", "Granada", 37.1773, -3.5986, "633444555", "alquiler@granada.com",
                "Excelente ubicación para estudiantes, gastos de comunidad incluidos.", R.drawable.ic_launcher_foreground));

        iniciales.add(new Vivienda(id++, "Loft de Lujo Exclusivo", Vivienda.TIPO_ALQUILER, 1850.0, 2, 110,
                "Calle Salamanca 101", "Madrid", 40.4285, -3.6820, "644555666", "lujo@madrid.es",
                "Loft exclusivo en barrio de Salamanca con acabados de diseño y conserje 24h.", R.drawable.ic_launcher_foreground));

        iniciales.add(new Vivienda(id++, "Apartamento Acogedor", Vivienda.TIPO_ALQUILER, 750.0, 2, 65,
                "Calle Gran Vía 22", "Bilbao", 43.2630, -2.9350, "655666777", "bilbao@alquiler.com",
                "Apartamento reformado cerca de transporte público y supermercados.", R.drawable.ic_launcher_foreground));

        iniciales.add(new Vivienda(id++, "Chalet Unifamiliar con Jardín", Vivienda.TIPO_COMPRA, 320000.0, 4, 210,
                "Urbanización Los Pinos 14", "Sevilla", 37.3891, -5.9845, "666777888", "ventas@sevilla.com",
                "Chalet independiente con jardín privado, piscina y garaje para 2 coches.", R.drawable.ic_launcher_foreground));

        iniciales.add(new Vivienda(id++, "Piso Céntrico para Reformar", Vivienda.TIPO_COMPRA, 145000.0, 3, 85,
                "Calle San Francisco 9", "Zaragoza", 41.6488, -0.8891, "677888999", "inmo@zaragoza.es",
                "Gran oportunidad de inversión en pleno centro histórico.", R.drawable.ic_launcher_foreground));

        return iniciales;
    }
}