package ar.edu.parcial_1_am_acn4av_difilippo_pinerua_vilca.activities;

import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import ar.edu.parcial_1_am_acn4av_difilippo_pinerua_vilca.R;
import ar.edu.parcial_1_am_acn4av_difilippo_pinerua_vilca.constants.PetType;
import ar.edu.parcial_1_am_acn4av_difilippo_pinerua_vilca.models.Pet;
import ar.edu.parcial_1_am_acn4av_difilippo_pinerua_vilca.service.FavoriteService;
import ar.edu.parcial_1_am_acn4av_difilippo_pinerua_vilca.service.PetService;
import ar.edu.parcial_1_am_acn4av_difilippo_pinerua_vilca.tasks.ImageDownloadTask;
import ar.edu.parcial_1_am_acn4av_difilippo_pinerua_vilca.util.PetErrorMessages;
import ar.edu.parcial_1_am_acn4av_difilippo_pinerua_vilca.util.PetImageLoader;
import ar.edu.parcial_1_am_acn4av_difilippo_pinerua_vilca.util.UiMetrics;

public class FavoritesActivity extends AppCompatActivity {

    private static final String FILTER_ALL = "All";

    private FirebaseAuth mAuth;
    private PetService petService;
    private FavoriteService favoriteService;

    private LinearLayout layoutPetContainer;
    private ProgressBar progressBar;
    private View errorContainer;
    private TextView errorMessage;
    private TextView emptyView;
    private View listScroll;
    private MaterialButton retryButton;

    private MaterialButton btnAll, btnDogs, btnCats;
    private String selectedType = FILTER_ALL;

    private int colorAccent;
    private int colorInactiveBg;

    private List<Pet> favoritePets = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_favorites);

        mAuth = FirebaseAuth.getInstance();
        petService = PetService.getInstance();
        favoriteService = FavoriteService.getInstance();

        FirebaseUser usuario = mAuth.getCurrentUser();
        if (usuario == null) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        TextView tvUserEmail = findViewById(R.id.tv_user_email);
        tvUserEmail.setText(usuario.getEmail());

        MaterialButton btnLogout = findViewById(R.id.btn_logout);
        btnLogout.setOnClickListener(v -> cerrarSesion());

        layoutPetContainer = findViewById(R.id.layout_pet_container);
        progressBar = findViewById(R.id.progress_bar);
        errorContainer = findViewById(R.id.error_container);
        errorMessage = findViewById(R.id.error_message);
        emptyView = findViewById(R.id.empty_view);
        listScroll = findViewById(R.id.list_scroll);
        retryButton = findViewById(R.id.retry_button);

        colorAccent = ContextCompat.getColor(this, R.color.accent);
        colorInactiveBg = ContextCompat.getColor(this, R.color.surface_variant);

        setupFilters();
        selectFilter(btnAll);
        setupBottomNav();

        retryButton.setOnClickListener(v -> loadFavorites(true));

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (mAuth.getCurrentUser() == null) {
            return;
        }
        loadFavorites(favoritePets.isEmpty());
    }

    private void setupBottomNav() {
        MaterialButton navPets = findViewById(R.id.nav_btn_pets);
        MaterialButton navAdoptions = findViewById(R.id.nav_btn_adoptions);
        MaterialButton navFavorites = findViewById(R.id.nav_btn_favorites);

        navFavorites.setBackgroundTintList(android.content.res.ColorStateList.valueOf(colorAccent));
        navFavorites.setTextColor(ContextCompat.getColor(this, R.color.white));

        navPets.setBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.TRANSPARENT));
        navPets.setTextColor(ContextCompat.getColor(this, R.color.nav_inactive));

        navAdoptions.setBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.TRANSPARENT));
        navAdoptions.setTextColor(ContextCompat.getColor(this, R.color.nav_inactive));

        navPets.setOnClickListener(v -> {
            Intent intent = new Intent(FavoritesActivity.this, PetListActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
            startActivity(intent);
        });

        navAdoptions.setOnClickListener(v -> {
            Intent intent = new Intent(FavoritesActivity.this, AdoptionsActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
            startActivity(intent);
        });
    }

    private void setupFilters() {
        btnAll = findViewById(R.id.btn_filter_all);
        btnDogs = findViewById(R.id.btn_filter_dogs);
        btnCats = findViewById(R.id.btn_filter_cats);

        btnAll.setOnClickListener(v -> {
            selectedType = FILTER_ALL;
            selectFilter(btnAll);
            renderCurrentFilter();
        });
        btnDogs.setOnClickListener(v -> {
            selectedType = PetType.DOG.type;
            selectFilter(btnDogs);
            renderCurrentFilter();
        });
        btnCats.setOnClickListener(v -> {
            selectedType = PetType.CAT.type;
            selectFilter(btnCats);
            renderCurrentFilter();
        });
    }

    private void selectFilter(MaterialButton selected) {
        for (MaterialButton btn : new MaterialButton[]{btnAll, btnDogs, btnCats}) {
            boolean isSelected = btn == selected;
            btn.setBackgroundTintList(android.content.res.ColorStateList.valueOf(
                    isSelected ? colorAccent : colorInactiveBg));
            btn.setTextColor(isSelected
                    ? ContextCompat.getColor(this, R.color.white)
                    : colorAccent);
        }
    }

    private void loadFavorites(boolean withSpinner) {
        if (withSpinner) {
            showLoading();
        }

        favoriteService.load(new FavoriteService.Callback<Set<String>>() {
            @Override
            public void onSuccess(Set<String> ids) {
                if (ids.isEmpty()) {
                    favoritePets.clear();
                    renderCurrentFilter();
                    return;
                }

                petService.fetchAll(new PetService.Callback<List<Pet>>() {
                    @Override
                    public void onSuccess(List<Pet> pets) {
                        List<Pet> filtered = new ArrayList<>();
                        for (Pet pet : pets) {
                            if (ids.contains(pet.getId())) {
                                filtered.add(pet);
                            }
                        }
                        favoritePets = filtered;
                        renderCurrentFilter();
                    }

                    @Override
                    public void onError(Exception e) {
                        showError(PetErrorMessages.messageRes(e));
                    }
                });
            }

            @Override
            public void onError(Exception e) {
                showError(R.string.error_favorites);
            }
        });
    }

    private void renderCurrentFilter() {
        List<Pet> filtered = new ArrayList<>();
        for (Pet pet : favoritePets) {
            if (FILTER_ALL.equalsIgnoreCase(selectedType)
                    || selectedType.equalsIgnoreCase(pet.getType())) {
                filtered.add(pet);
            }
        }
        renderFavorites(filtered);
    }

    private void showLoading() {
        progressBar.setVisibility(View.VISIBLE);
        errorContainer.setVisibility(View.GONE);
        emptyView.setVisibility(View.GONE);
        listScroll.setVisibility(View.GONE);
    }

    private void showContent() {
        progressBar.setVisibility(View.GONE);
        errorContainer.setVisibility(View.GONE);
        emptyView.setVisibility(View.GONE);
        listScroll.setVisibility(View.VISIBLE);
    }

    private void showError(int messageRes) {
        progressBar.setVisibility(View.GONE);
        listScroll.setVisibility(View.GONE);
        emptyView.setVisibility(View.GONE);
        errorContainer.setVisibility(View.VISIBLE);
        errorMessage.setText(messageRes);
    }

    private void showEmpty() {
        progressBar.setVisibility(View.GONE);
        errorContainer.setVisibility(View.GONE);
        listScroll.setVisibility(View.GONE);
        emptyView.setVisibility(View.VISIBLE);
        emptyView.setText(favoritePets.isEmpty()
                ? R.string.empty_favorites
                : R.string.empty_favorites_filter);
    }

    /**
     * Tarjeta copiada de PetListActivity.renderPets.
     * Si cambia el diseño del listado, replicar aca.
     */
    private void renderFavorites(List<Pet> pets) {
        layoutPetContainer.removeAllViews();
        int rendered = 0;

        for (Pet pet : pets) {
            MaterialCardView card = new MaterialCardView(this);
            LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
            );
            cardParams.setMargins(0, 0, 0, UiMetrics.px(this, R.dimen.spacing_14));
            card.setLayoutParams(cardParams);
            card.setRadius(UiMetrics.px(this, R.dimen.radius_md));
            card.setCardElevation(UiMetrics.px(this, R.dimen.elevation_card));
            card.setStrokeWidth(UiMetrics.px(this, R.dimen.stroke_thin));
            card.setStrokeColor(ContextCompat.getColor(this, R.color.outline));
            card.setCardBackgroundColor(ContextCompat.getColor(this, R.color.surface));
            card.setRippleColor(android.content.res.ColorStateList.valueOf(colorInactiveBg));
            card.setClickable(true);
            card.setFocusable(true);

            LinearLayout content = new LinearLayout(this);
            content.setOrientation(LinearLayout.HORIZONTAL);
            content.setGravity(Gravity.CENTER_VERTICAL);
            int cardPadding = UiMetrics.px(this, R.dimen.spacing_14);
            content.setPadding(cardPadding, cardPadding, cardPadding, cardPadding);

            int thumbnailSize = UiMetrics.px(this, R.dimen.list_thumbnail_size);
            ImageView image = new ImageView(this);
            LinearLayout.LayoutParams imgParams = new LinearLayout.LayoutParams(thumbnailSize, thumbnailSize);
            image.setLayoutParams(imgParams);
            image.setScaleType(ImageView.ScaleType.CENTER_CROP);

            if (pet.hasStoredImage()) {
                PetImageLoader.getInstance().load(
                        pet.getId(), pet.getImageVersion(), thumbnailSize, image);
            } else if (pet.getImageUrl() != null && !pet.getImageUrl().isEmpty()) {
                image.setImageResource(R.drawable.pet_placeholder);
                new ImageDownloadTask(image, thumbnailSize).execute(pet.getImageUrl());
            } else {
                image.setImageResource(R.drawable.pet_placeholder);
            }

            GradientDrawable imgBg = new GradientDrawable();
            imgBg.setCornerRadius(UiMetrics.px(this, R.dimen.radius_thumbnail));
            image.setClipToOutline(true);
            image.setBackground(imgBg);
            content.addView(image);

            LinearLayout textContainer = new LinearLayout(this);
            textContainer.setOrientation(LinearLayout.VERTICAL);
            LinearLayout.LayoutParams textContainerParams = new LinearLayout.LayoutParams(
                    0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f
            );
            textContainerParams.setMargins(UiMetrics.px(this, R.dimen.spacing_16), 0, 0, 0);
            textContainer.setLayoutParams(textContainerParams);
            textContainer.setGravity(Gravity.CENTER_VERTICAL);

            TextView nameText = new TextView(this);
            nameText.setText(pet.getName());
            UiMetrics.setTextSize(nameText, R.dimen.text_size_card_title);
            nameText.setTypeface(null, Typeface.BOLD);
            nameText.setTextColor(ContextCompat.getColor(this, R.color.text_primary));
            textContainer.addView(nameText);

            TextView breedText = new TextView(this);
            breedText.setText(pet.getBreed());
            UiMetrics.setTextSize(breedText, R.dimen.text_size_body_sm);
            breedText.setTextColor(ContextCompat.getColor(this, R.color.text_hint));
            LinearLayout.LayoutParams breedParams = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            breedParams.topMargin = UiMetrics.px(this, R.dimen.spacing_2);
            breedText.setLayoutParams(breedParams);
            textContainer.addView(breedText);

            TextView statusText = new TextView(this);
            statusText.setText(pet.isAdopted() ? getString(R.string.status_adopted) : getString(R.string.status_available));
            UiMetrics.setTextSize(statusText, R.dimen.text_size_caption_lg);
            statusText.setTypeface(null, Typeface.BOLD);
            statusText.setTextColor(ContextCompat.getColor(this,
                    pet.isAdopted() ? R.color.text_disabled : R.color.success));
            statusText.setPadding(
                    UiMetrics.px(this, R.dimen.spacing_10),
                    UiMetrics.px(this, R.dimen.spacing_4),
                    UiMetrics.px(this, R.dimen.spacing_10),
                    UiMetrics.px(this, R.dimen.spacing_4)
            );

            GradientDrawable statusBg = new GradientDrawable();
            statusBg.setCornerRadius(UiMetrics.px(this, R.dimen.radius_pill_sm));
            statusBg.setColor(ContextCompat.getColor(this,
                    pet.isAdopted() ? R.color.surface_disabled : R.color.success_container));
            statusText.setBackground(statusBg);

            LinearLayout.LayoutParams statusParams = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            statusParams.topMargin = UiMetrics.px(this, R.dimen.spacing_6);
            statusText.setLayoutParams(statusParams);
            textContainer.addView(statusText);

            content.addView(textContainer);

            ImageButton removeButton = new ImageButton(this);
            LinearLayout.LayoutParams removeParams = new LinearLayout.LayoutParams(
                    UiMetrics.px(this, R.dimen.action_button_size),
                    UiMetrics.px(this, R.dimen.action_button_size));
            removeButton.setLayoutParams(removeParams);
            removeButton.setBackgroundColor(Color.TRANSPARENT);
            int removePadding = UiMetrics.px(this, R.dimen.spacing_8);
            removeButton.setPadding(removePadding, removePadding, removePadding, removePadding);
            removeButton.setImageResource(R.drawable.ic_delete);
            removeButton.setColorFilter(ContextCompat.getColor(this, R.color.text_secondary));
            removeButton.setContentDescription(getString(R.string.remove_favorite));
            removeButton.setOnClickListener(v -> favoriteService.remove(pet.getId(),
                    new FavoriteService.Callback<Void>() {
                        @Override
                        public void onSuccess(Void unused) {
                            for (int i = favoritePets.size() - 1; i >= 0; i--) {
                                if (favoritePets.get(i).getId().equals(pet.getId())) {
                                    favoritePets.remove(i);
                                    break;
                                }
                            }
                            renderCurrentFilter();
                            Toast.makeText(FavoritesActivity.this,
                                    R.string.favorite_removed, Toast.LENGTH_SHORT).show();
                        }

                        @Override
                        public void onError(Exception e) {
                            Toast.makeText(FavoritesActivity.this,
                                    PetErrorMessages.messageRes(e), Toast.LENGTH_SHORT).show();
                        }
                    }));

            content.addView(removeButton);
            card.addView(content);

            card.setOnClickListener(v -> {
                Intent intent = new Intent(FavoritesActivity.this, PetDetailActivity.class);
                intent.putExtra("pet_id", pet.getId());
                startActivity(intent);
            });

            layoutPetContainer.addView(card);
            rendered++;
        }

        if (rendered == 0) {
            showEmpty();
        } else {
            showContent();
        }
    }

    private void cerrarSesion() {
        mAuth.signOut();
        petService.clear();
        PetImageLoader.getInstance().clear();
        favoriteService.clear();

        Intent intent = new Intent(FavoritesActivity.this, HomeActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
