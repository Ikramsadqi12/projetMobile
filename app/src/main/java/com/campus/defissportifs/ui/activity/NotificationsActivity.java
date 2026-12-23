package com.campus.defissportifs.ui.activity;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.view.View;
import android.view.ViewParent;
import android.widget.SimpleCursorAdapter;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.campus.defissportifs.R;
import com.campus.defissportifs.data.NotificationDao;
import com.campus.defissportifs.databinding.ActivityNotificationsBinding;
import com.campus.defissportifs.util.Constants;
import com.campus.defissportifs.util.DateUtils;
import com.campus.defissportifs.util.SessionManager;
import com.google.android.material.card.MaterialCardView;

/**
 * F11 - Notifications : ListView + SimpleCursorAdapter pour consulter les notifications.
 */
public class NotificationsActivity extends AppCompatActivity {

    private ActivityNotificationsBinding binding;
    private SessionManager sessionManager;
    private NotificationDao notificationDao;
    private SimpleCursorAdapter adapter;
    private long userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        sessionManager = new SessionManager(this);
        if (!sessionManager.isLoggedIn()) {
            finish();
            return;
        }

        binding = ActivityNotificationsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        notificationDao = new NotificationDao(this);
        userId = getIntent().getLongExtra(Constants.EXTRA_USER_ID, sessionManager.getUserId());

        binding.toolbar.setNavigationOnClickListener(v -> finish());
        binding.btnMarkAllRead.setOnClickListener(v -> {
            notificationDao.markAllAsRead(userId);
            loadNotifications();
        });

        setupListAdapter();
    }

    private void setupListAdapter() {
        String[] from = {"title", "message", "created_at", "is_read"};
        int[] to = {R.id.tvNotifTitle, R.id.tvNotifMessage, R.id.tvNotifDate, R.id.viewUnreadDot};

        adapter = new SimpleCursorAdapter(this, R.layout.item_notification, null, from, to, 0);
        adapter.setViewBinder((view, cursor, columnIndex) -> {
            int id = view.getId();
            if (id == R.id.tvNotifDate) {
                long createdAt = cursor.getLong(columnIndex);
                ((TextView) view).setText(DateUtils.formatDateTime(createdAt));
                return true;
            }
            if (id == R.id.viewUnreadDot) {
                boolean isRead = cursor.getInt(columnIndex) == 1;
                view.setVisibility(isRead ? View.GONE : View.VISIBLE);
                MaterialCardView card = findParentCard(view);
                if (card != null) {
                    card.setCardBackgroundColor(ContextCompat.getColor(
                            this, isRead ? R.color.surface : R.color.secondary_light));
                }
                return true;
            }
            return false;
        });

        binding.lvNotifications.setAdapter(adapter);
        binding.lvNotifications.setOnItemClickListener((parent, view, position, id) -> {
            Cursor c = (Cursor) parent.getItemAtPosition(position);
            boolean isRead = c.getInt(c.getColumnIndexOrThrow("is_read")) == 1;
            long challengeId = c.getLong(c.getColumnIndexOrThrow("challenge_id"));
            if (!isRead) {
                notificationDao.markAsRead(id);
            }
            if (challengeId > 0) {
                Intent intent = new Intent(this, ChallengeDetailActivity.class);
                intent.putExtra(Constants.EXTRA_CHALLENGE_ID, challengeId);
                startActivity(intent);
            }
        });
    }

    private MaterialCardView findParentCard(View child) {
        ViewParent parent = child.getParent();
        while (parent != null) {
            if (parent instanceof MaterialCardView) {
                return (MaterialCardView) parent;
            }
            parent = parent.getParent();
        }
        return null;
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadNotifications();
    }

    private void loadNotifications() {
        Cursor cursor = notificationDao.listByUserCursor(userId);
        adapter.changeCursor(cursor);
        boolean isEmpty = cursor.getCount() == 0;
        binding.tvEmptyNotifications.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
        binding.lvNotifications.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
    }

    @Override
    protected void onDestroy() {
        if (adapter != null) {
            adapter.changeCursor(null);
        }
        super.onDestroy();
    }
}
