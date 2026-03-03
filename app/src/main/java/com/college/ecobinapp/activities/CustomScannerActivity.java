package com.college.ecobinapp.activities;

import com.journeyapps.barcodescanner.CaptureActivity;
import com.journeyapps.barcodescanner.DecoratedBarcodeView;
import com.college.ecobinapp.R;

public class CustomScannerActivity extends CaptureActivity {

    @Override
    protected DecoratedBarcodeView initializeContent() {
        // Tell the scanner to use our custom industrial layout
        setContentView(R.layout.activity_custom_scanner);
        return findViewById(R.id.zxing_barcode_scanner);
    }
}