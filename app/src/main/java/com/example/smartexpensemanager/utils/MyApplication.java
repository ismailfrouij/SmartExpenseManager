package com.example.smartexpensemanager.utils;

import android.app.Application;
import io.realm.Realm;
import io.realm.RealmConfiguration;

/**
 * MyApplication — Initialise Realm au démarrage de l'application.
 * Déclaré dans AndroidManifest (android:name=".utils.MyApplication").
 */
public class MyApplication extends Application {

    @Override
    public void onCreate() {
        super.onCreate();

        // Initialisation de Realm
        Realm.init(this);

        RealmConfiguration config = new RealmConfiguration.Builder()
                .name("expenses.realm")
                .schemaVersion(1)
                .deleteRealmIfMigrationNeeded()
                .allowWritesOnUiThread(true)
                .allowQueriesOnUiThread(true)
                .build();

        Realm.setDefaultConfiguration(config);
    }
}
