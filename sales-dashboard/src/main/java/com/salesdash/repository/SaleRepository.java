package com.salesdash.repository;

import com.google.cloud.firestore.DocumentReference;
import com.google.cloud.firestore.DocumentSnapshot;
import com.google.cloud.firestore.Firestore;
import com.google.cloud.firestore.QueryDocumentSnapshot;
import com.salesdash.model.Sale;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ExecutionException;

/** Firestore access for the "sales" collection. */
@Repository
public class SaleRepository {

    private static final String COLLECTION = "sales";
    private final Firestore db;

    public SaleRepository(Firestore db) {
        this.db = db;
    }

    public List<Sale> findAll() {
        try {
            List<Sale> sales = new ArrayList<>();
            for (QueryDocumentSnapshot doc : db.collection(COLLECTION).get().get().getDocuments()) {
                sales.add(doc.toObject(Sale.class));
            }
            return sales;
        } catch (InterruptedException | ExecutionException e) {
            throw wrap(e);
        }
    }

    public Optional<Sale> findById(String id) {
        try {
            DocumentSnapshot doc = db.collection(COLLECTION).document(id).get().get();
            return doc.exists() ? Optional.ofNullable(doc.toObject(Sale.class)) : Optional.empty();
        } catch (InterruptedException | ExecutionException e) {
            throw wrap(e);
        }
    }

    /** Creates the document when the sale has no id, otherwise overwrites it. */
    public Sale save(Sale sale) {
        try {
            DocumentReference ref = (sale.getId() == null || sale.getId().isBlank())
                    ? db.collection(COLLECTION).document()
                    : db.collection(COLLECTION).document(sale.getId());
            ref.set(sale).get();
            sale.setId(ref.getId());
            return sale;
        } catch (InterruptedException | ExecutionException e) {
            throw wrap(e);
        }
    }

    public boolean existsById(String id) {
        try {
            return db.collection(COLLECTION).document(id).get().get().exists();
        } catch (InterruptedException | ExecutionException e) {
            throw wrap(e);
        }
    }

    public void deleteById(String id) {
        try {
            db.collection(COLLECTION).document(id).delete().get();
        } catch (InterruptedException | ExecutionException e) {
            throw wrap(e);
        }
    }

    private RuntimeException wrap(Exception e) {
        if (e instanceof InterruptedException) {
            Thread.currentThread().interrupt();
        }
        return new IllegalStateException("Firestore request failed: " + e.getMessage(), e);
    }
}
