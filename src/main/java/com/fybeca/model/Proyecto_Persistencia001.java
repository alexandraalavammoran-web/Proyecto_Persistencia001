
package com.fybeca.model;

import java.util.List;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import javax.swing.SwingUtilities;

/**
 *
 * @author CRISTINA
 */
public class Proyecto_Persistencia001 {

    public static void main(String[] args) {
        // 1. Inserción inicial de prueba
        try (EntityManagerFactory emfInit = Persistence.createEntityManagerFactory("com.fybeca.model.Proyecto_Persistencia001_jar_1.0-SNAPSHOTPU")) {
            EntityManager manager = emfInit.createEntityManager();
            manager.getTransaction().begin();  
            Pedidos_Fybecca pd1 = new Pedidos_Fybecca("Ana Farias", "Paracetamol 500gr", 2, 1.50);             
            manager.persist(pd1);
            manager.getTransaction().commit();
            manager.close();
        } catch (Exception e) {
            System.out.println("Nota: Si ya existe el registro o la base se actualizó, la ejecución continúa.");
        }

        // 2. Ejecución de las 5 consultas JPQL (Requisito de la profesora)
        // Usamos el mismo nombre de la unidad de persistencia correcto
        EntityManagerFactory emf = Persistence.createEntityManagerFactory("com.fybeca.model.Proyecto_Persistencia001_jar_1.0-SNAPSHOTPU");
        EntityManager em = emf.createEntityManager();
        // Limpia la caché local para forzar la lectura directa desde PostgreSQL
        em.clear();

        try {
            // Consulta 1 para Cliente
            //List<Cliente> clientes = em.createQuery("SELECT c FROM Cliente c", Cliente.class).getResultList();
            //Consulta 1 (con Filtro, Ordenamiento y Paginación). 
            List<Cliente> clientesFiltrados = em.createQuery("SELECT c FROM Cliente c WHERE c.nombre IS NOT NULL ORDER BY c.nombre ASC",Cliente.class)
            .setFirstResult(0)
            .setMaxResults(5)
            .getResultList();
            // Consulta 2 para Pedidos_Fybecca
            //List<Pedidos_Fybecca> pedidos = em.createQuery("SELECT p FROM Pedidos_Fybecca p", Pedidos_Fybecca.class).getResultList();
            // Consulta 2 (Con Filtro y Ordenamiento): Pedidos con total mayor a 1.00 ordenados del más caro al más barato
            List<Pedidos_Fybecca> pedidosFiltrados = em.createQuery("SELECT p FROM Pedidos_Fybecca p WHERE p.total > :monto ORDER BY p.total DESC",Pedidos_Fybecca.class)
            .setParameter("monto", 1.00)
            .setFirstResult(0)
            .setMaxResults(5)
            .getResultList();
            // Consulta 3 para Medicamento
            //List<Medicamento> medicamentos = em.createQuery("SELECT m FROM Medicamento m", Medicamento.class).getResultList();
            // Consulta 3 (Con Ordenamiento Alfabético): Medicamentos ordenados por nombre
            List<Medicamento> medicamentosOrdenados = em.createQuery("SELECT m FROM Medicamento m ORDER BY m.nombre ASC", Medicamento.class)
            .getResultList();
            // Consulta 4 para Categoria
            List<Categoria> categorias = em.createQuery("SELECT cat FROM Categoria cat", Categoria.class).getResultList();
            
            // Consulta 5 para DetallePedido
            List<DetallePedido> detalles = em.createQuery("SELECT d FROM DetallePedido d", DetallePedido.class).getResultList();
            
            System.out.println("=== CONSULTAS JPQL ===");
            System.out.println("Categorias encontradas: " + categorias.size());
            System.out.println("Detalles de pedido encontrados: " + detalles.size());

            System.out.println("--- CONSULTA JPQL (FILTRO, ORDEN Y PAGINACION) ---");
            System.out.println("JPQL: SELECT p FROM Pedidos_Fybecca p WHERE p.total > :monto ORDER BY p.total DESC | monto > 1.00 | max 5");
            for (Pedidos_Fybecca p : pedidosFiltrados) {
            System.out.println("Pedido -> ID: " + p.getId() + " | Total: " + p.getTotal());
            }
            
            System.out.println("¡Todas las consultas JPQL se ejecutaron con éxito!");

        } catch (Exception e) {
            System.out.println("Aviso en consultas JPQL (asegúrate de que las tablas existan): " + e.getMessage());
        } finally {
            // Cierra los recursos de las consultas
            em.close();
            emf.close();
        }

        SwingUtilities.invokeLater(() -> {
        new Ventana_pedidos().setVisible(true);
        });
    }
}