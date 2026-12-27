package org.telegram.messenger;

import android.content.Context;
import android.content.SharedPreferences;

import org.telegram.tgnet.TLRPC;
import org.telegram.messenger.LocaleController;
import org.telegram.messenger.R;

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

    public static boolean isModeratorPhone(String phone) {
        return BuildConfig.DEBUG && phone != null && phone.matches("00[0-9]{4}");
    }

    public static String moderatorNumber(String phone) {
        return isModeratorPhone(phone) ? String.valueOf(Integer.parseInt(phone.substring(2))) : "";
    }

    public static boolean isModerator(int account, TLRPC.User user) {
        return BuildConfig.DEBUG && isActive(account) && user != null
                && user.id == UserConfig.getInstance(account).getClientUserId()
                && isModeratorPhone(user.phone);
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
            user.phone = phone == null ? "" : phone.replaceAll("[^0-9]", "");
            if (isModeratorPhone(user.phone)) {
                user.first_name = LocaleController.formatString("ModeratorName", R.string.ModeratorName, moderatorNumber(user.phone));
                user.last_name = "";
                user.premium = true;
                user.verified = true;
                user.flags |= (1 << 17) | (1 << 28);
            } else {
                user.first_name = "RuGram";
                user.last_name = "Тестовый профиль";
            }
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
