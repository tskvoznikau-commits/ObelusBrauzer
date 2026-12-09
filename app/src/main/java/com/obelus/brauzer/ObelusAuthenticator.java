package com.obelus.brauzer;

import android.accounts.*;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;

public class ObelusAuthenticator extends AbstractAccountAuthenticator {
    private final Context ctx;

    public ObelusAuthenticator(Context c) { super(c); ctx = c; }

    @Override
    public Bundle addAccount(AccountAuthenticatorResponse response, String accountType, String authTokenType,
                             String[] requiredFeatures, Bundle options) {
        Intent i = new Intent(ctx, AuthActivity.class);
        i.putExtra(AccountManager.KEY_ACCOUNT_AUTHENTICATOR_RESPONSE, response);
        Bundle b = new Bundle();
        b.putParcelable(AccountManager.KEY_INTENT, i);
        return b;
    }

    @Override
    public Bundle getAuthToken(AccountAuthenticatorResponse response, Account account, String authTokenType, Bundle options) {
        Bundle b = new Bundle();
        b.putString(AccountManager.KEY_ACCOUNT_NAME, account.name);
        b.putString(AccountManager.KEY_ACCOUNT_TYPE, Const.TYPE);
        b.putString(AccountManager.KEY_AUTHTOKEN, AccountManager.get(ctx).getUserData(account, Const.K_AIP));
        return b;
    }

    @Override public Bundle editProperties(AccountAuthenticatorResponse r, String t) { throw new UnsupportedOperationException(); }
    @Override public Bundle confirmCredentials(AccountAuthenticatorResponse r, Account a, Bundle o) { return null; }
    @Override public String getAuthTokenLabel(String t) { return "Obelus Brauzer"; }
    @Override public Bundle updateCredentials(AccountAuthenticatorResponse r, Account a, String t, Bundle o) { return null; }

    @Override
    public Bundle hasFeatures(AccountAuthenticatorResponse r, Account a, String[] f) {
        Bundle b = new Bundle();
        b.putBoolean(AccountManager.KEY_BOOLEAN_RESULT, false);
        return b;
    }
}
