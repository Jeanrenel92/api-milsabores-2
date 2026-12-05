package cl.duoc.api_milsabores.config;

import java.util.List;

/** Catálogo inicial (igual al del frontend). */
final class DatosSemilla {

    private DatosSemilla() {
    }

    record ProductoSemilla(String codigo, String categoria, String nombre, int precio,
            String descripcion, String imagenUrl) {
    }

    static final List<String> CATEGORIAS = List.of(
            "Tortas Cuadradas",
            "Tortas Circulares",
            "Postres Individuales",
            "Productos Sin Azúcar",
            "Pastelería Tradicional",
            "Productos Sin Gluten",
            "Productos Vegana",
            "Tortas Especiales");

    static final List<ProductoSemilla> PRODUCTOS = List.of(
            new ProductoSemilla("TC001", "Tortas Cuadradas", "Torta Cuadrada de Chocolate", 45000, "Deliciosa torta cuadrada de chocolate.", "https://res.cloudinary.com/k79rzvch/image/upload/v1794137413/Torta_Cuadrada_de_Chocolate.png"),
            new ProductoSemilla("TC002", "Tortas Cuadradas", "Torta Cuadrada de Frutas", 50000, "Torta cuadrada decorada con frutas frescas.", "https://res.cloudinary.com/k79rzvch/image/upload/v1794137409/Torta_Cuadrada_de_Frutas.png"),
            new ProductoSemilla("TT001", "Tortas Circulares", "Torta Circular de Vainilla", 40000, "Suave torta circular de vainilla.", "https://res.cloudinary.com/k79rzvch/image/upload/v1794137406/Torta_Circular_de_Vainilla.png"),
            new ProductoSemilla("TT002", "Tortas Circulares", "Torta Circular de Manjar", 42000, "Torta circular rellena con delicioso manjar.", "https://res.cloudinary.com/k79rzvch/image/upload/v1794137405/Torta_Circular_de_Manjar.png"),
            new ProductoSemilla("PI001", "Postres Individuales", "Mousse de Chocolate", 5000, "Cremoso mousse individual de chocolate.", "https://res.cloudinary.com/k79rzvch/image/upload/v1794137400/Mousse_de_Chocolate.png"),
            new ProductoSemilla("PI002", "Postres Individuales", "Tiramisú Clásico", 5500, "Clásico tiramisú individual.", "https://res.cloudinary.com/k79rzvch/image/upload/v1794137404/Tiramis%C3%BA_Cl%C3%A1sico.png"),
            new ProductoSemilla("PSA001", "Productos Sin Azúcar", "Torta Sin Azúcar de Naranja", 48000, "Torta de naranja preparada sin azúcar.", "https://res.cloudinary.com/k79rzvch/image/upload/v1794137412/Torta_Sin_Az%C3%BAcar_de_Naranja.png"),
            new ProductoSemilla("PSA002", "Productos Sin Azúcar", "Cheesecake Sin Azúcar", 47000, "Cremoso cheesecake preparado sin azúcar.", "https://res.cloudinary.com/k79rzvch/image/upload/v1794137395/Cheesecake_Sin_Az%C3%BAcar.png"),
            new ProductoSemilla("PT001", "Pastelería Tradicional", "Empanada de Manzana", 3000, "Tradicional empanada rellena de manzana.", "https://res.cloudinary.com/k79rzvch/image/upload/v1794137397/Empanada_de_Manzana.png"),
            new ProductoSemilla("PT002", "Pastelería Tradicional", "Tarta de Santiago", 6000, "Tradicional tarta de Santiago.", "https://res.cloudinary.com/k79rzvch/image/upload/v1794137402/Tarta_de_Santiago.png"),
            new ProductoSemilla("PG001", "Productos Sin Gluten", "Brownie Sin Gluten", 4000, "Delicioso brownie preparado sin gluten.", "https://res.cloudinary.com/k79rzvch/image/upload/v1794137394/Brownie_Sin_Gluten.png"),
            new ProductoSemilla("PG002", "Productos Sin Gluten", "Pan Sin Gluten", 3500, "Pan artesanal preparado sin gluten.", "https://res.cloudinary.com/k79rzvch/image/upload/v1794137401/Pan_Sin_Gluten.png"),
            new ProductoSemilla("PV001", "Productos Vegana", "Torta Vegana de Chocolate", 50000, "Torta de chocolate preparada completamente con ingredientes veganos.", "https://res.cloudinary.com/k79rzvch/image/upload/v1794137412/Torta_Vegana_de_Chocolate.png"),
            new ProductoSemilla("PV002", "Productos Vegana", "Galletas Veganas de Avena", 4500, "Galletas de avena preparadas con ingredientes veganos.", "https://res.cloudinary.com/k79rzvch/image/upload/v1794137397/Galletas_Veganas_de_Avena.png"),
            new ProductoSemilla("TE001", "Tortas Especiales", "Torta Especial de Cumpleaños", 55000, "Torta especial para celebraciones de cumpleaños.", "https://res.cloudinary.com/k79rzvch/image/upload/v1794137412/Torta_Especial_de_Cumplea%C3%B1os.png"),
            new ProductoSemilla("TE002", "Tortas Especiales", "Torta Especial de Boda", 60000, "Torta especial diseñada para celebraciones de boda.", "https://res.cloudinary.com/k79rzvch/image/upload/v1794137410/Torta_Especial_de_Boda.png"));
}
