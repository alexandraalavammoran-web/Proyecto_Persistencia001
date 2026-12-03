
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
        String puName = "com.fybeca.model.Proyecto_Persistencia001_jar_1.0-SNAPSHOTPU";

        // 1. Inserción inicial de prueba
           try (EntityManagerFactory emfInit = Persistence.createEntityManagerFactory(puName)) {
           EntityManager manager = emfInit.createEntityManager();
           manager.getTransaction().begin();

           Pedidos_Fybecca pd1 = new Pedidos_Fybecca("Ana Farias", "Paracetamol 500gr", 2, 1.50);
           manager.persist(pd1);

           if (manager.createQuery("SELECT COUNT(m) FROM Medicamento m", Long.class).getSingleResult() == 0) {
           Medicamento medPrueba = new Medicamento();
           // medPrueba.setNombre("Paracetamol");
           // medPrueba.setStock(50);
          manager.persist(medPrueba);
    }

    if (manager.createQuery("SELECT COUNT(cat) FROM Categoria cat", Long.class).getSingleResult() == 0) {
        Categoria catPrueba = new Categoria();
        // catPrueba.setNombre("Analgésicos");
        manager.persist(catPrueba);
    }

    if (manager.createQuery("SELECT COUNT(c) FROM Cliente c", Long.class).getSingleResult() == 0) {
        Cliente cliPrueba = new Cliente();
        manager.persist(cliPrueba);
    }

    manager.getTransaction().commit();
    manager.close();
} catch (Exception e) {
    System.out.println("Nota: Si ya existe el registro o la base se actualizó, la ejecución continúa.");
}

        // 2. Ejecución de 3 consultas JPQL diferenciadas + 1 consulta con filtro, orden y paginación
        EntityManagerFactory emf = Persistence.createEntityManagerFactory(puName);
        EntityManager em = emf.createEntityManager();
        
        em.clear();
        
        try {
            // --- CONSULTA JPQL 1: Medicamentos ordenados alfabéticamente ---
            List<Medicamento> medicamentosOrdenados = em.createQuery(
                    "SELECT m FROM Medicamento m ORDER BY m.nombre ASC",
                    Medicamento.class
            ).getResultList();

            System.out.println("\n=== CONSULTA JPQL 1: MEDICAMENTOS ORDENADOS ===");
            System.out.println("JPQL: SELECT m FROM Medicamento m ORDER BY m.nombre ASC");
            System.out.println("Total encontrados: " + medicamentosOrdenados.size());
            for (Medicamento m : medicamentosOrdenados) {
                System.out.println("ID: " + m.getId() + " | Nombre: " + m.getNombre() + " | Stock: " + m.getStock());
            }

            // --- CONSULTA JPQL 2: Categorías con nombre definido (WHERE) ---
            List<Categoria> categoriasConNombre = em.createQuery(
                    "SELECT cat FROM Categoria cat WHERE cat.nombre IS NOT NULL",
                    Categoria.class
            ).getResultList();

            System.out.println("\n=== CONSULTA JPQL 2: CATEGORIAS CON NOMBRE ===");
            System.out.println("JPQL: SELECT cat FROM Categoria cat WHERE cat.nombre IS NOT NULL");
            System.out.println("Total categorias encontradas: " + categoriasConNombre.size());
            for (Categoria cat : categoriasConNombre) {
                System.out.println("ID: " + cat.getId() + " | Nombre: " + cat.getNombre());
            }

            // --- CONSULTA JPQL 3: Clientes filtrados por patrón con LIKE y parámetro ---
            List<Cliente> clientesFiltrados = em.createQuery(
                    "SELECT c FROM Cliente c WHERE LOWER(c.nombre) LIKE LOWER(:patron)",
                    Cliente.class
            )
            .setParameter("patron", "%a%")
            .getResultList();

            // Consulta JPQL sobre Cliente filtrando o consultando por ID
            List<Cliente> clientesPorId = em.createQuery(
            "SELECT c FROM Cliente c WHERE c.id IS NOT NULL ORDER BY c.id ASC",
             Cliente.class
             ).getResultList();

            System.out.println("\n=== CONSULTA JPQL 3: CLIENTES ===");
            System.out.println("JPQL: SELECT c FROM Cliente c");
            System.out.println("Total clientes encontrados: " + clientesPorId.size());
            for (Cliente c : clientesPorId) {
            System.out.println("Cliente: " + c);
}
            // --- CONSULTA JPQL 4: FILTRO, ORDENAMIENTO Y PAGINACION ---
            List<Pedidos_Fybecca> pedidosPaginados = em.createQuery(
                    "SELECT p FROM Pedidos_Fybecca p WHERE p.total > :monto ORDER BY p.total DESC",
                    Pedidos_Fybecca.class
            )
            .setParameter("monto", 1.00)
            .setFirstResult(0)
            .setMaxResults(5)
            .getResultList();
            System.out.println("\n=== CONSULTA JPQL 4: FILTRO, ORDEN Y PAGINACION ===");
            System.out.println("JPQL: SELECT p FROM Pedidos_Fybecca p WHERE p.total > :monto ORDER BY p.total DESC | monto > 1.00 | first=0, max=5");
            for (Pedidos_Fybecca p : pedidosPaginados) {
                System.out.println("Pedido -> ID: " + p.getId() + " | Total: " + p.getTotal());
            }

            System.out.println("\nTodas las consultas JPQL se ejecutaron con exito!");

        } catch (Exception e) {
            System.out.println("Error en consultas JPQL: " + e.getMessage());
            e.printStackTrace();
        } finally {
            
            em.close();
            emf.close();
        }

        SwingUtilities.invokeLater(() -> {
            new Ventana_pedidos().setVisible(true);
        });
    }
}