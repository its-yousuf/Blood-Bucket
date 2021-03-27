package com.example.bloodbucket.adapters;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentStatePagerAdapter;

import com.example.bloodbucket.models.FragmentModel;

import java.util.List;

public class ViewPagerAdapter extends FragmentStatePagerAdapter {

    public static final String TAG = "ViewPagerAdapter";
    private List<FragmentModel> fragmentModelList;

    public ViewPagerAdapter(@NonNull FragmentManager fm, int behavior) {
        super(fm, behavior);
    }

    public ViewPagerAdapter(@NonNull FragmentManager fm, List<FragmentModel> fragmentModelList) {
        super(fm);
        this.fragmentModelList = fragmentModelList;
    }

    @NonNull
    @Override
    public Fragment getItem(int position) {
        return fragmentModelList.get(position).getFragment();
    }

    @Override
    public int getCount() {
        return fragmentModelList.size();
    }

    @Nullable
    @Override
    public CharSequence getPageTitle(int position) {
        return fragmentModelList.get(position).getTitle();
    }
}
