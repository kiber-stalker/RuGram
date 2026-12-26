package org.telegram.messenger;

import android.content.Context;
import android.content.SharedPreferences;

import org.telegram.tgnet.TLRPC;

import java.util.ArrayList;

/**
 * Local-only login used by Debug builds when the RuGram test backend is unavailable.
 * It never creates a server authorization or sends authentication requests.
 */
public final class RuGramLocalTestSession {
    private static final String PREFS_NAME = "rugram_local_test_session";

    private RuGramLocalTestSession() {
    }

    private static SharedPreferences preferences() {
        return ApplicationLoader.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    private static String accountKey(int account) {
        return "account_" + account;
    }

    public static boolean isStored(int account) {
        return ApplicationLoader.applicationContext != null && preferences().getBoolean(accountKey(account), false);
    }

    public static boolean isActive(int account) {
        return BuildConfig.DEBUG && isStored(account);
    }

    public static void clear(int account) {
        if (ApplicationLoader.applicationContext != null) {
            preferences().edit().remove(accountKey(account)).apply();
        }
    }

    public static boolean activate(int account, String phone) {
        if (!BuildConfig.DEBUG || ApplicationLoader.applicationContext == null) {
            return false;
        }

        UserConfig userConfig = UserConfig.getInstance(account);
        userConfig.loadConfig();
        if (userConfig.isClientActivated()) {
            return false;
        }

        try {
            MessagesController.getInstance(account).cleanup();
            userConfig.clearConfig();
            MessagesController.getInstance(account).cleanup();
            MessagesStorage.getInstance(account).cleanup(true);

            // Set the marker before setCurrentUser(): its normal profile initialization can
            // request server data, which ConnectionsManager blocks for this local session.
            preferences().edit().putBoolean(accountKey(account), true).apply();

            TLRPC.TL_user user = new TLRPC.TL_user();
            user.id = 1_900_000_000L + account;
            user.flags = (1 << 1) | (1 << 2) | (1 << 4) | (1 << 5) | (1 << 6);
            user.self = true;
            user.first_name = "RuGram";
            user.last_name = "Тестовый профиль";
            user.phone = phone == null ? "" : phone.replaceAll("[^0-9]", "");
            user.photo = new TLRPC.TL_userProfilePhotoEmpty();
            user.status = new TLRPC.TL_userStatusEmpty();

            userConfig.syncContacts = false;
            userConfig.setCurrentUser(user);
            userConfig.setDialogsLoadOffset(0, Integer.MAX_VALUE, 0, 0, 0, 0, 0);
            userConfig.setDialogsLoadOffset(1, Integer.MAX_VALUE, 0, 0, 0, 0, 0);
            userConfig.saveConfig(true);

            ArrayList<TLRPC.User> users = new ArrayList<>();
            users.add(user);
            MessagesStorage.getInstance(account).putUsersAndChats(users, null, true, true);
            MessagesController.getInstance(account).putUser(user, false);
            MessagesController.getInstance(account).putDialogsEndReachedAfterRegistration();
            return true;
        } catch (Throwable error) {
            try {
                userConfig.clearConfig();
                MessagesController.getInstance(account).cleanup();
                MessagesStorage.getInstance(account).cleanup(true);
            } catch (Throwable cleanupError) {
                FileLog.e(cleanupError);
            }
            clear(account);
            FileLog.e(error);
            return false;
        }
    }
}
