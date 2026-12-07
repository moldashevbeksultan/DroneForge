package com.example.droneforge.fragments;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.ContextMenu;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.core.view.MenuHost;
import androidx.core.view.MenuProvider;
import androidx.lifecycle.Lifecycle;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.droneforge.R;
import com.example.droneforge.activities.PartDetailActivity;
import com.example.droneforge.adapters.PartAdapter;
import com.example.droneforge.databinding.FragmentCatalogContentBinding;
import com.example.droneforge.db.PartDao;
import com.example.droneforge.model.Part;
import com.example.droneforge.utils.LanguageManager;

import java.util.List;
public class CatalogFragment extends BasePlaceholderFragment {

    private static final String FAVORITES_PREFS = "DroneForgeFavorites";
    private static final String FAVORITE_IDS_KEY = "partIds";
    private static final int SORT_NONE = 0;
    private static final int SORT_PRICE = 1;
    private static final int SORT_WEIGHT = 2;

    private FragmentCatalogContentBinding catalogBinding;
    private PartDao partDao;
    private PartAdapter partAdapter;
    private Part selectedPart;
    private String[] categoryKeys;
    private int selectedCategoryPosition;
    private int selectedSort = SORT_NONE;

    @Override
    protected String getScreenName() {
        return getString(R.string.catalog_screen_title);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        binding.textPlaceholder.setVisibility(View.GONE);
        binding.textContent.setVisibility(View.GONE);
        binding.customContent.setVisibility(View.VISIBLE);
        catalogBinding = FragmentCatalogContentBinding.inflate(
                getLayoutInflater(), binding.customContent, true);

        partDao = new PartDao(requireContext());
        partAdapter = new PartAdapter(requireContext(), new PartAdapter.PartActionListener() {
            @Override
            public void onPartClick(Part part) {
                openPartDetails(part);
            }

            @Override
            public void onPartLongClick(View anchor, Part part) {
                selectedPart = part;
                requireActivity().openContextMenu(catalogBinding.recyclerParts);
            }

            @Override
            public void onPartDetails(Part part) {
                openPartDetails(part);
            }
        });

        catalogBinding.recyclerParts.setLayoutManager(new LinearLayoutManager(requireContext()));
        catalogBinding.recyclerParts.setAdapter(partAdapter);
        registerForContextMenu(catalogBinding.recyclerParts);
        configureCategorySpinner();
        addOptionsMenu();
    }

    private void configureCategorySpinner() {
        String[] categoryLabels = getResources().getStringArray(R.array.part_category_filters);
        categoryKeys = getResources().getStringArray(R.array.part_category_keys);
        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(
                requireContext(), android.R.layout.simple_spinner_item, categoryLabels);
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        catalogBinding.spinnerCategory.setAdapter(spinnerAdapter);
        catalogBinding.spinnerCategory.setOnItemSelectedListener(
                new android.widget.AdapterView.OnItemSelectedListener() {
                    @Override
                    public void onItemSelected(android.widget.AdapterView<?> parent, View view,
                                               int position, long id) {
                        selectedCategoryPosition = position;
                        loadParts();
                    }

                    @Override
                    public void onNothingSelected(android.widget.AdapterView<?> parent) {
                    }
                });
    }

    private void addOptionsMenu() {
        MenuHost menuHost = requireActivity();
        menuHost.addMenuProvider(new MenuProvider() {
            @Override
            public void onCreateMenu(@NonNull Menu menu, @NonNull MenuInflater menuInflater) {
                menuInflater.inflate(R.menu.menu_catalog_options, menu);
            }

            @Override
            public boolean onMenuItemSelected(@NonNull MenuItem item) {
                int itemId = item.getItemId();
                if (itemId == R.id.action_sort_price) {
                    selectedSort = SORT_PRICE;
                    loadParts();
                    return true;
                }
                if (itemId == R.id.action_sort_weight) {
                    selectedSort = SORT_WEIGHT;
                    loadParts();
                    return true;
                }
                if (itemId == R.id.action_settings) {
                    Toast.makeText(requireContext(), R.string.settings_coming_soon,
                            Toast.LENGTH_SHORT).show();
                    return true;
                }
                return false;
            }
        }, getViewLifecycleOwner(), Lifecycle.State.RESUMED);
    }

    private void loadParts() {
        String category = categoryKeys[selectedCategoryPosition];
        List<Part> parts;
        if (selectedSort == SORT_PRICE) {
            parts = category.isEmpty()
                    ? partDao.getAllOrderByPrice()
                    : partDao.getByCategoryOrderByPrice(category);
        } else if (selectedSort == SORT_WEIGHT) {
            parts = category.isEmpty()
                    ? partDao.getAllOrderByWeight()
                    : partDao.getByCategoryOrderByWeight(category);
        } else {
            parts = category.isEmpty() ? partDao.getAll() : partDao.getByCategory(category);
        }

        partAdapter.setParts(parts);
        catalogBinding.textPartCount.setText(LanguageManager.getQuantityString(
                requireContext(), R.plurals.part_count, parts.size(), parts.size()));
        Log.d("DroneDB", "Каталог, фильтр=" +
                (category.isEmpty() ? "all" : category) + ", элементов=" + parts.size());
    }

    private void openPartDetails(Part part) {
        Intent intent = new Intent(requireContext(), PartDetailActivity.class);
        intent.putExtra(PartDetailActivity.EXTRA_PART, part);
        startActivity(intent);
    }

    @Override
    public void onCreateContextMenu(@NonNull ContextMenu menu, @NonNull View view,
                                    @Nullable ContextMenu.ContextMenuInfo menuInfo) {
        super.onCreateContextMenu(menu, view, menuInfo);
        requireActivity().getMenuInflater().inflate(R.menu.menu_part_context, menu);
    }

    @Override
    public boolean onContextItemSelected(@NonNull MenuItem item) {
        if (selectedPart == null) {
            return super.onContextItemSelected(item);
        }

        if (item.getItemId() == R.id.action_add_favorite) {
            SharedPreferences preferences = requireContext().getSharedPreferences(
                    FAVORITES_PREFS, Context.MODE_PRIVATE);
            java.util.Set<String> favorites = new java.util.HashSet<>(
                    preferences.getStringSet(FAVORITE_IDS_KEY, new java.util.HashSet<String>()));
            favorites.add(String.valueOf(selectedPart.getId()));
            preferences.edit().putStringSet(FAVORITE_IDS_KEY, favorites).apply();
            Toast.makeText(requireContext(), R.string.part_added_favorite, Toast.LENGTH_SHORT).show();
            return true;
        }

        if (item.getItemId() == R.id.action_delete_part) {
            confirmPartDeletion(selectedPart);
            return true;
        }

        return super.onContextItemSelected(item);
    }

    private void confirmPartDeletion(final Part part) {
        new AlertDialog.Builder(requireContext())
                .setTitle(R.string.confirm_delete_part_title)
                .setMessage(LanguageManager.getString(
                        requireContext(), R.string.confirm_delete_part_message, part.getName()))
                .setNegativeButton(R.string.cancel_button, null)
                .setPositiveButton(R.string.delete_part, new android.content.DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(android.content.DialogInterface dialog, int which) {
                        int deletedRows = partDao.delete(part.getId());
                        if (deletedRows > 0) {
                            Toast.makeText(requireContext(), R.string.part_deleted, Toast.LENGTH_SHORT).show();
                            loadParts();
                        } else {
                            Toast.makeText(requireContext(), R.string.part_not_deleted, Toast.LENGTH_SHORT).show();
                        }
                        selectedPart = null;
                    }
                })
                .setOnCancelListener(new android.content.DialogInterface.OnCancelListener() {
                    @Override
                    public void onCancel(android.content.DialogInterface dialog) {
                        selectedPart = null;
                    }
                })
                .show();
    }

    @Override
    public void onDestroyView() {
        catalogBinding = null;
        partAdapter = null;
        selectedPart = null;
        super.onDestroyView();
    }
}
