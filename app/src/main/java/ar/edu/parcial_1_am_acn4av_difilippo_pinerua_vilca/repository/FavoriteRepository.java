package ar.edu.parcial_1_am_acn4av_difilippo_pinerua_vilca.repository;

import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.SetOptions;

import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Persistence layer for the user's favorite pet ids.
 * The favorites document id is the user uid and petIds is an array of pet ids.
 */
public class FavoriteRepository {

    public interface Callback<T> {
        void onSuccess(T value);

        void onError(Exception e);
    }

    private static final String COLLECTION_FAVORITES = "favorites";
    private static final String FIELD_PET_IDS = "petIds";

    private static FavoriteRepository instance;

    private final FirebaseFirestore db = FirebaseFirestore.getInstance();

    private FavoriteRepository() {
    }

    public static synchronized FavoriteRepository getInstance() {
        if (instance == null) {
            instance = new FavoriteRepository();
        }
        return instance;
    }

    public void fetchIds(String uid, Callback<Set<String>> callback) {
        db.collection(COLLECTION_FAVORITES)
                .document(uid)
                .get()
                .addOnSuccessListener(document -> {
                    @SuppressWarnings("unchecked")
                    List<String> ids = (List<String>) document.get(FIELD_PET_IDS);
                    callback.onSuccess(ids != null ? new HashSet<>(ids) : new HashSet<>());
                })
                .addOnFailureListener(callback::onError);
    }

    public void add(String uid, String petId, Callback<Void> callback) {
        update(uid, FieldValue.arrayUnion(petId), callback);
    }

    public void remove(String uid, String petId, Callback<Void> callback) {
        update(uid, FieldValue.arrayRemove(petId), callback);
    }

    private void update(String uid, Object petIdsValue, Callback<Void> callback) {
        Map<String, Object> data = Collections.singletonMap(FIELD_PET_IDS, petIdsValue);
        db.collection(COLLECTION_FAVORITES)
                .document(uid)
                .set(data, SetOptions.merge())
                .addOnSuccessListener(unused -> callback.onSuccess(null))
                .addOnFailureListener(callback::onError);
    }
}
