package com.smartparking.app.ui;

import android.nfc.NfcAdapter;
import android.nfc.Tag;
import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.smartparking.app.R;
import com.smartparking.app.data.dto.UserOut;
import com.smartparking.app.data.network.ApiError;
import com.smartparking.app.data.network.ApiException;
import com.smartparking.app.data.network.ResultCallback;
import com.smartparking.app.data.prefs.TokenStore;
import com.smartparking.app.data.repo.AuthRepository;
import com.smartparking.app.util.NfcHelper;
import com.smartparking.app.util.UiUtils;

public class BindCardActivity extends AppCompatActivity {

    private TextView tvStatus;
    private TextInputEditText etUid;
    private MaterialButton btnBind;
    private ProgressBar progress;

    private NfcAdapter nfcAdapter;
    private final AuthRepository authRepository = new AuthRepository();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_bind_card);

        tvStatus = findViewById(R.id.tvStatus);
        etUid = findViewById(R.id.etUid);
        btnBind = findViewById(R.id.btnBind);
        progress = findViewById(R.id.progress);

        nfcAdapter = NfcAdapter.getDefaultAdapter(this);
        if (nfcAdapter == null) {
            tvStatus.setText(R.string.bind_status_no_nfc);
        }

        btnBind.setOnClickListener(v -> bind());
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (nfcAdapter != null) {
            nfcAdapter.enableReaderMode(
                    this,
                    tag -> runOnUiThread(() -> onTagRead(tag)),
                    NfcAdapter.FLAG_READER_NFC_A
                            | NfcAdapter.FLAG_READER_NFC_B
                            | NfcAdapter.FLAG_READER_NFC_F
                            | NfcAdapter.FLAG_READER_NFC_V,
                    null);
        }
    }

    @Override
    protected void onPause() {
        if (nfcAdapter != null) {
            nfcAdapter.disableReaderMode(this);
        }
        super.onPause();
    }

    private void onTagRead(Tag tag) {
        String uid = NfcHelper.bytesToHex(tag.getId());
        etUid.setText(uid);
        tvStatus.setText("Карта считана: " + uid);
    }

    private void bind() {
        String uid = etUid.getText() == null ? "" : etUid.getText().toString().trim();
        if (uid.isEmpty()) {
            UiUtils.toast(this, "Приложите карту или введите UID");
            return;
        }
        if (uid.length() > 50) {
            UiUtils.toast(this, "UID карты — не более 50 символов");
            return;
        }

        setLoading(true);
        authRepository.bindCard(uid, new ResultCallback<UserOut>() {
            @Override
            public void onSuccess(UserOut data) {
                setLoading(false);
                if (data != null) {
                    TokenStore.get().saveUser(data);
                }
                UiUtils.toast(BindCardActivity.this, "Карта привязана");
                finish();
            }

            @Override
            public void onError(ApiException error) {
                setLoading(false);
                if (error.getType() == ApiError.UNAUTHORIZED) {
                    UiUtils.sessionExpired(BindCardActivity.this);
                } else if (error.getType() == ApiError.CONFLICT) {
                    UiUtils.toast(BindCardActivity.this,
                            "Эта карта уже привязана к другому пользователю");
                } else {
                    UiUtils.toast(BindCardActivity.this, error.getMessage());
                }
            }
        });
    }

    private void setLoading(boolean value) {
        progress.setVisibility(value ? View.VISIBLE : View.GONE);
        btnBind.setEnabled(!value);
    }
}
