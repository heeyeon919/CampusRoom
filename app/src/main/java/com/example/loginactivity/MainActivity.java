package com.example.loginactivity;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    BottomNavigationView bottomNav;

    // 전체 게시글 목록
    private final ArrayList<Listing> listingList = new ArrayList<>();
    private FilterCriteria currentFilter = null;

    // Fragment TAG
    private static final String TAG_HOME = "HOME";
    private static final String TAG_WRITE = "WRITE";
    private static final String TAG_FAVORITE = "FAVORITE";
    private static final String TAG_CHAT = "CHAT";
    private static final String TAG_MY = "MY";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        bottomNav = findViewById(R.id.bottomNav);

        if (savedInstanceState == null) {
            FragmentManager fm = getSupportFragmentManager();
            FragmentTransaction ft = fm.beginTransaction();

            Fragment home = new HomeFragment();
            Fragment write = new WriteFragment();
            Fragment favorite = new FavoriteFragment();
            Fragment chat = new ChatFragment();
            Fragment my = new MyFragment();

            ft.add(R.id.main_container, home, TAG_HOME);
            ft.add(R.id.main_container, write, TAG_WRITE);
            ft.add(R.id.main_container, favorite, TAG_FAVORITE);
            ft.add(R.id.main_container, chat, TAG_CHAT);
            ft.add(R.id.main_container, my, TAG_MY);

            // Home만 show, 나머지는 hide
            ft.hide(write);
            ft.hide(favorite);
            ft.hide(chat);
            ft.hide(my);

            ft.commit();
        }

        bottomNav.setSelectedItemId(R.id.nav_home);

        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();

            if (id == R.id.nav_home) {
                showFragment(TAG_HOME);
                return true;
            } else if (id == R.id.nav_write) {
                showFragment(TAG_WRITE);
                return true;
            } else if (id == R.id.nav_favorite) {
                showFragment(TAG_FAVORITE);
                return true;
            } else if (id == R.id.nav_chat) {
                showFragment(TAG_CHAT);
                return true;
            } else if (id == R.id.nav_my) {
                showFragment(TAG_MY);
                return true;
            }
            return false;
        });
    }

    // show / hide 방식
    private void showFragment(String tagToShow) {
        FragmentManager fm = getSupportFragmentManager();
        FragmentTransaction ft = fm.beginTransaction();

        Fragment home = fm.findFragmentByTag(TAG_HOME);
        Fragment write = fm.findFragmentByTag(TAG_WRITE);
        Fragment fav = fm.findFragmentByTag(TAG_FAVORITE);
        Fragment chat = fm.findFragmentByTag(TAG_CHAT);
        Fragment my = fm.findFragmentByTag(TAG_MY);

        if (home != null) ft.hide(home);
        if (write != null) ft.hide(write);
        if (fav != null) ft.hide(fav);
        if (chat != null) ft.hide(chat);
        if (my != null) ft.hide(my);

        Fragment target = fm.findFragmentByTag(tagToShow);
        if (target != null) {
            ft.show(target);
        }

        ft.commit();
    }

    // WriteFragment에서 홈으로 돌아올 때 사용
    public void selectHomeTab() {
        if (bottomNav != null) {
            bottomNav.setSelectedItemId(R.id.nav_home);
        }
    }

    // 게시글 추가
    public void addListing(Listing listing) {
        listingList.add(0, listing);
    }

    public ArrayList<Listing> getListingList() {
        return listingList;
    }

    public void setCurrentFilter(FilterCriteria f) {
        currentFilter = f;
    }

    public FilterCriteria getCurrentFilter() {
        return currentFilter;
    }
}
