package software.ulpgc.controlpresencia.infrastructure.adapters.out;

import software.ulpgc.controlpresencia.architecture.model.Building;
import software.ulpgc.controlpresencia.architecture.model.Organization;
import software.ulpgc.controlpresencia.architecture.ports.BuildingReader;
import software.ulpgc.controlpresencia.architecture.ports.BuildingWriter;

import java.util.List;

public final class DatabaseSeeder {
    private DatabaseSeeder() {}

    public static void seedIfEmpty(BuildingReader reader, BuildingWriter writer) {
        if (!reader.getAll().isEmpty()) return;
        Organization org = new Organization("org-01", "Servicios Globales Canarios S.L.", "B-35123456");
        writer.write(List.of(
                new Building("bld-01", "Sede Central - Oficina Tecnologica", "Calle Mayor de Triana 12, Las Palmas de Gran Canaria", org, true),
                new Building("bld-02", "Tienda Triana - Zona Comercial", "Calle Triana 88, Las Palmas de Gran Canaria", org, true),
                new Building("bld-03", "Hospital Insular - Area de Urgencias", "Avenida Maritima del Sur s/n, Las Palmas de Gran Canaria", org, true)
        ));
    }
}
