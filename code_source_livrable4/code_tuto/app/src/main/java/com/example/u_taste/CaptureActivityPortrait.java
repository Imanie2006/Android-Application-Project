package com.example.u_taste;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.Toast;

import androidx.annotation.Nullable;

import com.journeyapps.barcodescanner.BarcodeCallback;
import com.journeyapps.barcodescanner.BarcodeResult;
import com.journeyapps.barcodescanner.CompoundBarcodeView;

/**
 * Custom barcode scanner activity in PORTRAIT.
 * It scans continuously and returns the first valid barcode
 * to the calling activity under the "barcode" extra.
 */
public class CaptureActivityPortrait extends Activity {

    private CompoundBarcodeView barcodeView;
    private boolean resultSent = false;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        barcodeView = new CompoundBarcodeView(this);
        barcodeView.setLayoutParams(new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
        ));

        setContentView(barcodeView);

        // Start continuous decoding
        barcodeView.decodeContinuous(callback);
    }

    private final BarcodeCallback callback = new BarcodeCallback() {
        @Override
        public void barcodeResult(BarcodeResult result) {
            if (result == null || result.getText() == null || result.getText().isEmpty()) {
                return;
            }

            if (!resultSent) {
                resultSent = true;
                handleResult(result.getText());
            }
        }
    };

    private void handleResult(String barcode) {
        Toast.makeText(this, "Scanned: " + barcode, Toast.LENGTH_SHORT).show();

        Intent data = new Intent();
        data.putExtra("barcode", barcode);
        setResult(RESULT_OK, data);

        // Small delay so the user can see the toast
        barcodeView.postDelayed(this::finish, 500);
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (barcodeView != null) {
            barcodeView.resume();
        }
    }

    @Override
    protected void onPause() {
        if (barcodeView != null) {
            barcodeView.pause();
        }
        super.onPause();
    }

    @Override
    protected void onDestroy() {
        if (barcodeView != null) {
            barcodeView.pause();
        }
        super.onDestroy();
    }
}
