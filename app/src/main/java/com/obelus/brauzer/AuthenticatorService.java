package com.obelus.brauzer;

import android.app.Service;
import android.content.Intent;
import android.os.IBinder;

public class AuthenticatorService extends Service {
    private ObelusAuthenticator auth;

    @Override public void onCreate() { auth = new ObelusAuthenticator(this); }
    @Override public IBinder onBind(Intent intent) { return auth.getIBinder(); }
}
