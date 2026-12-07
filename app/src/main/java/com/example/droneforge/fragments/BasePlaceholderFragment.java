package com.example.droneforge.fragments;

import android.content.Context;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.droneforge.databinding.FragmentPlaceholderBinding;

public abstract class BasePlaceholderFragment extends Fragment {

    protected FragmentPlaceholderBinding binding;
    protected abstract String getScreenName();

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        logLifecycle("onAttach");
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        logLifecycle("onCreate");
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        logLifecycle("onCreateView");
        binding = FragmentPlaceholderBinding.inflate(inflater, container, false);
        binding.textPlaceholder.setText(getScreenName());
        binding.textContent.setVisibility(View.GONE);
        return binding.getRoot();
    }

    @Override
    public void onStart() {
        super.onStart();
        logLifecycle("onStart");
    }

    @Override
    public void onResume() {
        super.onResume();
        logLifecycle("onResume");
    }

    @Override
    public void onPause() {
        logLifecycle("onPause");
        super.onPause();
    }

    @Override
    public void onStop() {
        logLifecycle("onStop");
        super.onStop();
    }

    @Override
    public void onDestroyView() {
        logLifecycle("onDestroyView");
        binding = null;
        super.onDestroyView();
    }

    @Override
    public void onDestroy() {
        logLifecycle("onDestroy");
        super.onDestroy();
    }

    @Override
    public void onDetach() {
        logLifecycle("onDetach");
        super.onDetach();
    }

    private void logLifecycle(String eventName) {
        Log.d("DroneForgeFragmentLifecycle", getClass().getSimpleName() + "." + eventName);
    }
}
