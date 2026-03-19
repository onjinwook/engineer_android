
package com.robotis.camera;

import androidx.appcompat.app.AppCompatActivity;

public class NoSearchActivity extends AppCompatActivity {
    @Override
    public boolean onSearchRequested() {
        return false;
    }
}
