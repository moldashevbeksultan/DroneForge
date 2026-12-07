package com.example.droneforge.fragments;

import android.content.Intent;
import android.database.sqlite.SQLiteException;
import android.os.Bundle;
import android.util.Log;
import android.view.ContextMenu;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.droneforge.R;
import com.example.droneforge.activities.BuildDetailActivity;
import com.example.droneforge.databinding.FragmentMyBuildsContentBinding;
import com.example.droneforge.db.BuildDao;
import com.example.droneforge.dialogs.BuildNameDialog;
import com.example.droneforge.dialogs.ConfirmDeleteDialog;
import com.example.droneforge.model.Build;

import java.util.List;

public class MyBuildsFragment extends BasePlaceholderFragment {

    private FragmentMyBuildsContentBinding buildsBinding;
    private BuildDao buildDao;
    private List<Build> builds;
    private long selectedBuildId = -1;

    @Override
    protected String getScreenName() {
        return getString(R.string.my_builds_screen_title);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        binding.customContent.setVisibility(View.VISIBLE);
        buildsBinding = FragmentMyBuildsContentBinding.inflate(
                getLayoutInflater(), binding.customContent, true);
        buildDao = new BuildDao(requireContext());

        registerForContextMenu(buildsBinding.listBuilds);
        buildsBinding.listBuilds.setOnItemClickListener(
                new AdapterView.OnItemClickListener() {
                    @Override
                    public void onItemClick(AdapterView<?> parent, View itemView,
                                            int position, long id) {
                        openBuildDetails(builds.get(position));
                    }
                });

        registerDialogResults();
        loadBuilds();
    }

    private void registerDialogResults() {
        getParentFragmentManager().setFragmentResultListener(
                BuildNameDialog.REQUEST_KEY, getViewLifecycleOwner(),
                new androidx.fragment.app.FragmentResultListener() {
                    @Override
                    public void onFragmentResult(@NonNull String requestKey, @NonNull Bundle result) {
                        String newName = result.getString(BuildNameDialog.RESULT_NAME);
                        if (selectedBuildId < 0 || newName == null || newName.trim().isEmpty()) {
                            return;
                        }
                        try {
                            int updatedRows = buildDao.updateName(selectedBuildId, newName.trim());
                            if (updatedRows > 0) {
                                Toast.makeText(requireContext(), R.string.build_renamed,
                                        Toast.LENGTH_SHORT).show();
                                loadBuilds();
                            } else {
                                Log.w("DroneBuilds", "Переименование не изменило ни одной строки.");
                                Toast.makeText(requireContext(), R.string.build_rename_error,
                                        Toast.LENGTH_SHORT).show();
                            }
                        } catch (SQLiteException exception) {
                            Log.e("DroneBuilds", "Ошибка переименования сборки.", exception);
                            Toast.makeText(requireContext(), R.string.build_rename_error,
                                    Toast.LENGTH_LONG).show();
                        } finally {
                            selectedBuildId = -1;
                        }
                    }
                });

        getParentFragmentManager().setFragmentResultListener(
                ConfirmDeleteDialog.REQUEST_KEY, getViewLifecycleOwner(),
                new androidx.fragment.app.FragmentResultListener() {
                    @Override
                    public void onFragmentResult(@NonNull String requestKey, @NonNull Bundle result) {
                        long buildId = result.getLong(ConfirmDeleteDialog.RESULT_BUILD_ID, -1);
                        if (buildId < 0) {
                            Log.e("DroneBuilds", "Диалог удаления вернул некорректный ID сборки.");
                            return;
                        }
                        try {
                            int deletedRows = buildDao.delete(buildId);
                            if (deletedRows > 0) {
                                Toast.makeText(requireContext(), R.string.build_deleted,
                                        Toast.LENGTH_SHORT).show();
                                loadBuilds();
                            } else {
                                Log.w("DroneBuilds", "Сборка для удаления не найдена: " + buildId);
                                Toast.makeText(requireContext(), R.string.build_delete_error,
                                        Toast.LENGTH_SHORT).show();
                            }
                        } catch (SQLiteException exception) {
                            Log.e("DroneBuilds", "Ошибка удаления сборки.", exception);
                            Toast.makeText(requireContext(), R.string.build_delete_error,
                                    Toast.LENGTH_LONG).show();
                        }
                    }
                });
    }

    private void loadBuilds() {
        builds = buildDao.getAll();
        if (builds.isEmpty()) {
            buildsBinding.listBuilds.setVisibility(View.GONE);
            buildsBinding.textBuildsEmpty.setVisibility(View.VISIBLE);
            return;
        }

        buildsBinding.textBuildsEmpty.setVisibility(View.GONE);
        buildsBinding.listBuilds.setVisibility(View.VISIBLE);
        ArrayAdapter<Build> adapter = new ArrayAdapter<>(
                requireContext(), android.R.layout.simple_list_item_1, builds);
        buildsBinding.listBuilds.setAdapter(adapter);
    }

    private void openBuildDetails(Build build) {
        Intent intent = new Intent(requireContext(), BuildDetailActivity.class);
        intent.putExtra(BuildDetailActivity.EXTRA_BUILD, build);
        startActivity(intent);
    }

    @Override
    public void onCreateContextMenu(@NonNull ContextMenu menu, @NonNull View view,
                                    @Nullable ContextMenu.ContextMenuInfo menuInfo) {
        super.onCreateContextMenu(menu, view, menuInfo);
        if (menuInfo instanceof AdapterView.AdapterContextMenuInfo) {
            AdapterView.AdapterContextMenuInfo itemInfo =
                    (AdapterView.AdapterContextMenuInfo) menuInfo;
            if (builds != null && itemInfo.position >= 0 && itemInfo.position < builds.size()) {
                selectedBuildId = builds.get(itemInfo.position).getId();
                requireActivity().getMenuInflater().inflate(R.menu.menu_build_context, menu);
            }
        }
    }

    @Override
    public boolean onContextItemSelected(@NonNull MenuItem item) {
        if (selectedBuildId < 0) {
            return super.onContextItemSelected(item);
        }

        Build selectedBuild = findBuildById(selectedBuildId);
        if (selectedBuild == null) {
            selectedBuildId = -1;
            return super.onContextItemSelected(item);
        }

        if (item.getItemId() == R.id.action_rename_build) {
            BuildNameDialog.newInstance(selectedBuild.getName())
                    .show(getParentFragmentManager(), "rename_build_dialog");
            return true;
        }
        if (item.getItemId() == R.id.action_delete_build) {
            ConfirmDeleteDialog.newInstance(selectedBuild.getId(), selectedBuild.getName())
                    .show(getParentFragmentManager(), "confirm_delete_build_dialog");
            return true;
        }
        return super.onContextItemSelected(item);
    }

    private Build findBuildById(long buildId) {
        for (Build build : builds) {
            if (build.getId() == buildId) {
                return build;
            }
        }
        return null;
    }

    @Override
    public void onResume() {
        super.onResume();
        if (buildDao != null && buildsBinding != null) {
            loadBuilds();
        }
    }

    @Override
    public void onDestroyView() {
        buildsBinding = null;
        builds = null;
        selectedBuildId = -1;
        super.onDestroyView();
    }
}
