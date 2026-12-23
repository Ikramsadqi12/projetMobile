package com.campus.defissportifs;

import android.app.Activity;
import android.app.Application;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.campus.defissportifs.model.Role;
import com.campus.defissportifs.ui.activity.LoginActivity;
import com.campus.defissportifs.ui.activity.RegisterActivity;
import com.campus.defissportifs.util.RoleThemeUtils;
import com.campus.defissportifs.util.SessionManager;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.tabs.TabLayout;

/**
 * Application principale : applique les marges système (Edge-to-Edge) et le thème couleur du rôle.
 */
public class DefisApplication extends Application {

    @Override
    public void onCreate() {
        super.onCreate();
        registerActivityLifecycleCallbacks(new ActivityLifecycleCallbacks() {
            @Override
            public void onActivityPostCreated(@NonNull Activity activity, @Nullable Bundle savedInstanceState) {
                View content = activity.findViewById(android.R.id.content);
                if (content == null) return;

                applyRoleThemeColors(activity, content);

                ViewCompat.setOnApplyWindowInsetsListener(content, (v, windowInsets) -> {
                    Insets bars = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars());
                    v.setPadding(bars.left, bars.top, bars.right, 0);
                    if (v instanceof ViewGroup && ((ViewGroup) v).getChildCount() > 0) {
                        View rootChild = ((ViewGroup) v).getChildAt(0);
                        rootChild.setPadding(
                                rootChild.getPaddingLeft(),
                                rootChild.getPaddingTop(),
                                rootChild.getPaddingRight(),
                                bars.bottom
                        );
                        if (rootChild instanceof ViewGroup) {
                            ((ViewGroup) rootChild).setClipToPadding(false);
                        }
                    }
                    return WindowInsetsCompat.CONSUMED;
                });
            }

            @Override
            public void onActivityResumed(@NonNull Activity activity) {
                View content = activity.findViewById(android.R.id.content);
                if (content != null) {
                    applyRoleThemeColors(activity, content);
                }
            }

            @Override public void onActivityCreated(@NonNull Activity activity, @Nullable Bundle savedInstanceState) {}
            @Override public void onActivityStarted(@NonNull Activity activity) {}
            @Override public void onActivityPaused(@NonNull Activity activity) {}
            @Override public void onActivityStopped(@NonNull Activity activity) {}
            @Override public void onActivitySaveInstanceState(@NonNull Activity activity, @Nullable Bundle outState) {}
            @Override public void onActivityDestroyed(@NonNull Activity activity) {}
        });
    }

    private void applyRoleThemeColors(@NonNull Activity activity, @NonNull View content) {
        if (activity instanceof LoginActivity || activity instanceof RegisterActivity) {
            content.setBackgroundColor(ContextCompat.getColor(activity, R.color.primary_dark));
            return;
        }
        SessionManager session = new SessionManager(activity);
        if (!session.isLoggedIn()) {
            content.setBackgroundColor(ContextCompat.getColor(activity, R.color.primary_dark));
            return;
        }
        Role role = session.getUserRole();
        int darkColor = RoleThemeUtils.getDarkColor(activity, role);
        int primaryColor = RoleThemeUtils.getPrimaryColor(activity, role);

        content.setBackgroundColor(darkColor);

        MaterialToolbar toolbar = activity.findViewById(R.id.toolbar);
        if (toolbar != null) {
            toolbar.setBackgroundColor(primaryColor);
        }

        FloatingActionButton fab = activity.findViewById(R.id.fabCreateChallenge);
        if (fab != null) {
            fab.setBackgroundTintList(ColorStateList.valueOf(primaryColor));
        }

        TabLayout tabs = activity.findViewById(R.id.tabLayout);
        if (tabs != null) {
            tabs.setSelectedTabIndicatorColor(primaryColor);
            tabs.setTabTextColors(
                    ContextCompat.getColor(activity, R.color.text_muted),
                    primaryColor
            );
        }
    }
}
