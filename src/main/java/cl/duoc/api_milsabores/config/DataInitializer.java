package cl.duoc.api_milsabores.config;

import cl.duoc.api_milsabores.model.Categoria;
import cl.duoc.api_milsabores.model.Producto;
import cl.duoc.api_milsabores.model.Rol;
import cl.duoc.api_milsabores.model.Usuario;
import cl.duoc.api_milsabores.repository.CategoriaRepository;
import cl.duoc.api_milsabores.repository.ProductoRepository;
import cl.duoc.api_milsabores.repository.UsuarioRepository;
import java.time.LocalDate;
import java.util.Locale;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/** Carga catálogo inicial y cuenta admin si faltan. */
@Component
public class DataInitializer implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final CategoriaRepository categorias;
    private final ProductoRepository productos;
    private final UsuarioRepository usuarios;
    private final PasswordEncoder passwordEncoder;
    private final AppProperties props;

    public DataInitializer(CategoriaRepository categorias, ProductoRepository productos,
            UsuarioRepository usuarios, PasswordEncoder passwordEncoder, AppProperties props) {
        this.categorias = categorias;
        this.productos = productos;
        this.usuarios = usuarios;
        this.passwordEncoder = passwordEncoder;
        this.props = props;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (categorias.count() == 0) {
            DatosSemilla.CATEGORIAS.forEach(nombre -> categorias.save(new Categoria(nombre)));
            log.info("Categorías iniciales cargadas: {}", DatosSemilla.CATEGORIAS.size());
        }

        if (productos.count() == 0) {
            for (DatosSemilla.ProductoSemilla semilla : DatosSemilla.PRODUCTOS) {
                Producto p = new Producto(semilla.codigo());
                p.setNombre(semilla.nombre());
                p.setDescripcion(semilla.descripcion());
                p.setPrecio(semilla.precio());
                p.setImagenUrl(semilla.imagenUrl());
                p.setStock(semilla.stock());
                p.setStockCritico(semilla.stockCritico());
                p.setCategoria(categorias.findByNombreIgnoreCase(semilla.categoria()).orElseThrow());
                productos.save(p);
            }
            log.info("Productos iniciales cargados: {}", DatosSemilla.PRODUCTOS.size());
        }

        crearAdministradorSiFalta();
    }

    private void crearAdministradorSiFalta() {
        if (usuarios.countByRol(Rol.ADMIN) > 0) {
            return;
        }
        String correo = props.admin().correo().trim().toLowerCase(Locale.ROOT);
        if (usuarios.existsByCorreo(correo)) {
            log.warn("No hay administradores y el correo {} ya pertenece a un cliente: "
                    + "define ADMIN_CORREO con otro correo para crear la cuenta admin.", correo);
            return;
        }

        Usuario admin = new Usuario();
        admin.setRun(runDisponible());
        admin.setNombre("Administrador");
        admin.setApellidos("Mil Sabores");
        admin.setCorreo(correo);
        admin.setPasswordHash(passwordEncoder.encode(props.admin().password()));
        admin.setFechaNacimiento(LocalDate.of(1990, 1, 1));
        admin.setRegion("Región Metropolitana de Santiago");
        admin.setComuna("Santiago");
        admin.setDireccion("Santiago, Chile");
        admin.setRol(Rol.ADMIN);
        usuarios.save(admin);
        log.info("Cuenta administradora creada: {}", correo);
    }

    /** RUN válido no usado por otro usuario. */
    private String runDisponible() {
        for (String run : new String[] {"111111111", "222222222", "333333333"}) {
            if (!usuarios.existsByRun(run)) {
                return run;
            }
        }
        throw new IllegalStateException("No hay un RUN disponible para la cuenta administradora.");
    }
}
