package ar.edu.parcial_1_am_acn4av_difilippo_pinerua_vilca.service;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import java.util.HashSet;
import java.util.Set;

import ar.edu.parcial_1_am_acn4av_difilippo_pinerua_vilca.repository.FavoriteRepository;

/**
 * Business layer for favorites. Keeps an in-memory set of the current user's
 * favorite pet ids and delegates persistence to FavoriteRepository.
 */
public class FavoriteService {

    public interface Callback<T> {
        void onSuccess(T value);

        void onError(Exception e);
    }

    private static final String ERROR_NOT_AUTHENTICATED = "not_authenticated";

    private static FavoriteService instance;

    private final FavoriteRepository repository = FavoriteRepository.getInstance();
    private final Set<String> favoriteIds = new HashSet<>();

    private boolean loaded;
    private String cachedUid;

    private FavoriteService() {
    }

    public static synchronized FavoriteService getInstance() {
        if (instance == null) {
            instance = new FavoriteService();
        }
        return instance;
    }

    public void load(Callback<Set<String>> callback) {
        String uid;
        try {
            uid = requireUid();
        } catch (Exception e) {
            callback.onError(e);
            return;
        }

        if (loaded && uid.equals(cachedUid)) {
            callback.onSuccess(new HashSet<>(favoriteIds));
            return;
        }

        repository.fetchIds(uid, new FavoriteRepository.Callback<Set<String>>() {
            @Override
            public void onSuccess(Set<String> ids) {
                favoriteIds.clear();
                favoriteIds.addAll(ids);
                cachedUid = uid;
                loaded = true;
                callback.onSuccess(new HashSet<>(favoriteIds));
            }

            @Override
            public void onError(Exception e) {
                callback.onError(e);
            }
        });
    }

    public boolean isFavorite(String petId) {
        return petId != null && favoriteIds.contains(petId);
    }

    public void toggle(String petId, Callback<Boolean> callback) {
        String uid;
        try {
            uid = requireUid();
        } catch (Exception e) {
            callback.onError(e);
            return;
        }

        if (!loaded || !uid.equals(cachedUid)) {
            load(new Callback<Set<String>>() {
                @Override
                public void onSuccess(Set<String> ids) {
                    toggle(petId, callback);
                }

                @Override
                public void onError(Exception e) {
                    callback.onError(e);
                }
            });
            return;
        }

        if (favoriteIds.contains(petId)) {
            repository.remove(uid, petId, new FavoriteRepository.Callback<Void>() {
                @Override
                public void onSuccess(Void value) {
                    favoriteIds.remove(petId);
                    callback.onSuccess(false);
                }

                @Override
                public void onError(Exception e) {
                    callback.onError(e);
                }
            });
        } else {
            repository.add(uid, petId, new FavoriteRepository.Callback<Void>() {
                @Override
                public void onSuccess(Void value) {
                    favoriteIds.add(petId);
                    callback.onSuccess(true);
                }

                @Override
                public void onError(Exception e) {
                    callback.onError(e);
                }
            });
        }
    }

    public void remove(String petId, Callback<Void> callback) {
        String uid;
        try {
            uid = requireUid();
        } catch (Exception e) {
            callback.onError(e);
            return;
        }

        repository.remove(uid, petId, new FavoriteRepository.Callback<Void>() {
            @Override
            public void onSuccess(Void value) {
                favoriteIds.remove(petId);
                callback.onSuccess(null);
            }

            @Override
            public void onError(Exception e) {
                callback.onError(e);
            }
        });
    }

    public void clear() {
        favoriteIds.clear();
        loaded = false;
        cachedUid = null;
    }

    private String requireUid() {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) {
            throw new IllegalStateException(ERROR_NOT_AUTHENTICATED);
        }
        return user.getUid();
    }
}
