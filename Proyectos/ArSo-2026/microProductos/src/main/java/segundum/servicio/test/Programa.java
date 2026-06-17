package segundum.servicio.test;

import java.io.File;
import java.time.LocalDate;

import segundum.modelo.Categoria;
import segundum.modelo.Producto;
import segundum.modelo.Usuario;
import segundum.servicio.IServicioCategorias;
import segundum.servicio.IServicioUsuarios;
import segundum.servicio.IServicioProductos;
import servicio.FactoriaServicios;

public class Programa {

	public static void main(String[] args) throws Exception {
		
		
		/**
		 * TEST Categorías
		 */
		IServicioCategorias servicioCategorias = FactoriaServicios.getServicio(IServicioCategorias.class);
		
		File carpeta = new File("xml/");
		File[] archivos = carpeta.listFiles();
		if (archivos != null) {
			for (File f: archivos) {
				servicioCategorias.crearJerarquia(carpeta.getName() + "/" + f.getName());
			}
		}
		
		servicioCategorias.modificarCategoria("8", "cambio descripcion");
		
		System.out.println("\n-- Test 1 - Categorías raíz:");
		for (Categoria categoriaRaiz : servicioCategorias.getCategoriasRaiz()) {
			System.out.println(categoriaRaiz);
		}
		
		System.out.println("\n-- Test 2 - Subcategorías de la categoría con id 5709 -> 'Fiestas y celebraciones':");
		for (Categoria subcategoria : servicioCategorias.getSubcategorias("5709")) {
			System.out.println(subcategoria);
		}
		
		
		
		/**
		 * TEST Usuarios
		 */
		IServicioUsuarios servicioUsuarios = FactoriaServicios.getServicio(IServicioUsuarios.class);
		
		System.out.println("\n-- Test 3 - Usuarios:");
		
		String email = "alvaro.roldan@um.es";
		String nombre = "Álvaro";
		String apellidos = "Roldán";
		
		String id = servicioUsuarios.altaUsuario(email, nombre, apellidos);
		
		System.out.println("Listado de usuarios existentes en la base de datos:");
		for (Usuario u : servicioUsuarios.getUsuarios()) {
			System.out.println(u);
		}

		
		Usuario usuario = servicioUsuarios.getUsuarios().get(0);
		// Orden de los atributos para modificación: id, nombre, apellidos, clave, fechaNacimiento, telefono
		servicioUsuarios.modificarUsuario(usuario.getId(), null, "Roldán Martínez");

		System.out.println("Usuario con modificaciones:");
		for (Usuario u : servicioUsuarios.getUsuarios()) {
			System.out.println(u);
		}
		
		

		
		/**
		 * TEST Productos
		 */	
		IServicioProductos servicioProductos = FactoriaServicios.getServicio(IServicioProductos.class);
	
		System.out.println("\n-- Test 4 - Productos:");
		
		String titulo = "Paraguas";
		String descripcion = "Paraguas amplio para dos personas";
		float precio = 20;
		String estado = "NUEVO";
 		String categoriaId = "166"; // Ropa y accesorios
 		boolean envioDisponible = false;
 		String vendedorId = id;
 		 
		String productoId = servicioProductos.altaProducto(titulo, descripcion
				  , precio
				  , estado
		   		  , categoriaId
		   		  , envioDisponible
		   		  , vendedorId);

		servicioProductos.asignarLugarRecogida(productoId, "Espinardo", -1.1700, 38.0183);

		float nuevoPrecio = 30;
		servicioProductos.modificarProducto(productoId, nuevoPrecio, null);


		servicioProductos.addVisualizacion(productoId);
		servicioProductos.addVisualizacion(productoId);
		servicioProductos.addVisualizacion(productoId);
		
		
		
		String otroTitulo = "Mesa herramientas";
		String otraDescripcion = "Mesa con cajones para guardar herramientas";
		float otroPrecio = 150;
		String otroEstado = "BUEN_ESTADO";
 		String otraCategoriaId = "3919"; // Mesas de trabajo  --> ancestro 632
 		boolean otroEnvioDisponible = true;
 		String otroVendedorId = id;
 		
 		
		String otroProductoId = servicioProductos.altaProducto(otroTitulo, otraDescripcion
				  , otroPrecio
				  , otroEstado
		   		  , otraCategoriaId
		   		  , otroEnvioDisponible
		   		  , otroVendedorId);
		
		servicioProductos.addVisualizacion(otroProductoId);

		// deben aparecer los dos productos
		System.out.println("Resumen de productos del mes:");
		for (String resumenProducto: servicioProductos.resumenMensual(String.valueOf(LocalDate.now().getMonthValue())
																	, String.valueOf(LocalDate.now().getYear()))) {
			System.out.println(resumenProducto);
		}

		
		// Orden de los atributos para búsqueda: categoriaId, descripcion, estado, precio
		// debe aparecer solo "Mesa herramientas", buscamos por un ancestro (categoriaId) para probar la recursividad de la query nativa	
		System.out.println("Test búsqueda por categoría (632 - Bricolaje):");
		for (Producto productoResultado: servicioProductos.buscarProductos("632", null, null, null)) {
			System.out.println(productoResultado.toString());
		}
		
		// debe aparecer solo "Paraguas", buscamos por precio máximo
		System.out.println("Test búsqueda por precio (<= 40):");
		for (Producto productoResultado: servicioProductos.buscarProductos(null, null, null, String.valueOf(40))) {
			System.out.println(productoResultado.toString());
		}
		
		// debe aparecer solo "Mesa herramientas", buscamos por descripción (probamos la conversión a minúsculas)
		System.out.println("Test búsqueda por descripción (que contenga HERRAMIENTAS):");
		for (Producto productoResultado: servicioProductos.buscarProductos(null, "HERRAMIENTAS", null, null)) {
			System.out.println(productoResultado.toString());
		}
		
		// debe aparecer solo "Paraguas", buscamos por estado: "Paraguas" (NUEVO) > "COMO_NUEVO" > "Mesa herramientas" (BUEN_ESTADO)
		System.out.println("Test búsqueda por estado (igual o mejor a COMO_NUEVO):");
		for (Producto productoResultado: servicioProductos.buscarProductos("166", null, "COMO_NUEVO", null)) {
			System.out.println(productoResultado.toString());
		}
	}		
}
