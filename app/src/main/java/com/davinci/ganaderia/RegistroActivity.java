package com.davinci.ganaderia;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class RegistroActivity extends AppCompatActivity {

    private FirebaseAuth auth;
    private FirebaseFirestore db;

    private EditText etNombre;
    private EditText etCampo;
    private EditText etEmail;
    private EditText etPassword;
    private Button btnRegistrar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_registro);

        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        etNombre = findViewById(R.id.etNombreRegistro);
        etCampo = findViewById(R.id.etCampoRegistro);
        etEmail = findViewById(R.id.etEmailRegistro);
        etPassword = findViewById(R.id.etPasswordRegistro);
        btnRegistrar = findViewById(R.id.btnRegistrar);
        TextView tvIrALogin = findViewById(R.id.tvIrALogin);

        btnRegistrar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                registrarUsuario();
            }
        });

        tvIrALogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
    }

    private void registrarUsuario() {
        final String nombre = etNombre.getText().toString().trim();
        final String campo = etCampo.getText().toString().trim();
        final String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        if (TextUtils.isEmpty(nombre) || TextUtils.isEmpty(campo)
                || TextUtils.isEmpty(email) || TextUtils.isEmpty(password)) {
            Toast.makeText(this, R.string.registro_error_vacio, Toast.LENGTH_SHORT).show();
            return;
        }

        if (password.length() < 6) {
            Toast.makeText(this, R.string.registro_error_password, Toast.LENGTH_SHORT).show();
            return;
        }

        btnRegistrar.setEnabled(false);

        auth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, new OnCompleteListener<AuthResult>() {
                    @Override
                    public void onComplete(@NonNull Task<AuthResult> task) {
                        if (task.isSuccessful()) {
                            FirebaseUser user = auth.getCurrentUser();
                            if (user != null) {
                                guardarPerfilEnFirestore(user.getUid(), nombre, campo, email);
                            }
                        } else {
                            btnRegistrar.setEnabled(true);
                            String error = task.getException() != null
                                    ? task.getException().getMessage()
                                    : getString(R.string.registro_error_crear);
                            Toast.makeText(RegistroActivity.this,
                                    getString(R.string.registro_error_formato, error),
                                    Toast.LENGTH_LONG).show();
                        }
                    }
                });
    }

    private void guardarPerfilEnFirestore(String uid, String nombre, String campo, String email) {
        Map<String, Object> perfil = new HashMap<>();
        perfil.put("nombre", nombre);
        perfil.put("campo", campo);
        perfil.put("email", email);

        db.collection("usuarios").document(uid)
                .set(perfil)
                .addOnSuccessListener(new OnSuccessListener<Void>() {
                    @Override
                    public void onSuccess(Void unused) {
                        Toast.makeText(RegistroActivity.this,
                                R.string.registro_ok,
                                Toast.LENGTH_SHORT).show();
                        Intent intent = new Intent(RegistroActivity.this, HomeActivity.class);
                        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                        startActivity(intent);
                        finish();
                    }
                })
                .addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        btnRegistrar.setEnabled(true);
                        Toast.makeText(RegistroActivity.this,
                                getString(R.string.registro_error_perfil, e.getMessage()),
                                Toast.LENGTH_LONG).show();
                    }
                });
    }
}