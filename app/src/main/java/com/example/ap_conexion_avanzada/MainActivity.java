package com.example.ap_conexion_avanzada;

import android.os.Bundle;
import android.os.StrictMode;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {
    ListView listView;
    ArrayList <Producto> listaProductos= new ArrayList<>();
    String apiUrl = "http://demoapi.somee.com/api/productos";
    EditText txtProducto , txtPrecio, txtUnidad,txtCategoria;
    Button BtnAgregar;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        StrictMode.setThreadPolicy(new StrictMode.ThreadPolicy.Builder().permitNetwork().build());

        listView=findViewById(R.id.listViewProductos);

        txtProducto=findViewById(R.id.txtProducto);
        txtPrecio=findViewById(R.id.txtPrecio);
        txtUnidad=findViewById(R.id.txtUnidad);
        txtCategoria=findViewById(R.id.txtCategoria);
        BtnAgregar=findViewById(R.id.btnAgregar);
        
        cargarProductos();
        
        BtnAgregar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                agregarProducto();
            }
        });
    }

    private void agregarProducto() {
        new Thread(new Runnable() {
            @Override
            public void run() {

                try {
                    URL url = new URL(apiUrl);
                    HttpURLConnection con = (HttpURLConnection) url.openConnection();
                    con.setRequestMethod("POST");
                    con.setRequestProperty("Content-Type", "application/json; charset=utf-8");
                    con.setRequestProperty("Accept", "application/json");
                    con.setDoOutput(true);

                    JSONObject nuevo = new JSONObject();
                    nuevo.put("idEmpresa", 1);
                    nuevo.put("producto1", txtProducto.getText().toString());
                    try {
                        nuevo.put("precio", Double.parseDouble(txtPrecio.getText().toString()));
                    } catch (NumberFormatException e) {
                        nuevo.put("precio", 0.0);
                    }
                    nuevo.put("unidadMedida", txtUnidad.getText().toString());
                    nuevo.put("categoria", txtCategoria.getText().toString());

                    try(OutputStream os = con.getOutputStream()) {
                        byte[] input = nuevo.toString().getBytes("utf-8");
                        os.write(input, 0, input.length);
                    }

                    final int responseCode = con.getResponseCode();

                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            if (responseCode == HttpURLConnection.HTTP_OK || responseCode == HttpURLConnection.HTTP_CREATED || responseCode == 200) {
                                Toast.makeText(MainActivity.this, "Producto agregado", Toast.LENGTH_SHORT).show();
                                txtProducto.setText("");
                                txtPrecio.setText("");
                                txtUnidad.setText("");
                                txtCategoria.setText("");
                                cargarProductos();
                            } else {
                                Toast.makeText(MainActivity.this, "Error al agregar: " + responseCode, Toast.LENGTH_SHORT).show();
                            }
                        }
                    });

                } catch (Exception e) {
                    e.printStackTrace();
                    final String errorMsg = e.getMessage();
                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            Toast.makeText(MainActivity.this, "Error: " + errorMsg, Toast.LENGTH_SHORT).show();
                        }
                    });
                }
            }
        }).start();
    }

    private void cargarProductos() {
        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    URL url = new URL(apiUrl);
                    HttpURLConnection con = (HttpURLConnection) url.openConnection();
                    con.setRequestMethod("GET");
                    
                    int responseCode = con.getResponseCode();
                    if(responseCode == HttpURLConnection.HTTP_OK) {
                        BufferedReader reader = new BufferedReader(new InputStreamReader(con.getInputStream()));
                        StringBuilder respuesta = new StringBuilder();
                        String linea;
                        while ((linea = reader.readLine()) != null) {
                            respuesta.append(linea);
                        }
                        
                        final ArrayList<Producto> tempList = new ArrayList<>();
                        JSONArray array = new JSONArray(respuesta.toString());
                        for (int i = 0; i < array.length(); i++) {
                            JSONObject obj = array.getJSONObject(i);
                            Producto p = new Producto();
                            
                            // Parseo ID
                            p.setIdProducto(obj.optInt("idProducto", obj.optInt("IdProducto", 0)));
                            
                            // LÓGICA CORREGIDA: Priorizar 'producto1' que es lo que viene en tu JSON
                            String nombre = obj.optString("producto1", "");
                            
                            // Si producto1 no está o es nulo, intentamos otras variantes por si acaso
                            if (nombre.isEmpty() || nombre.equals("null")) {
                                nombre = obj.optString("Producto", "");
                            }
                            if (nombre.isEmpty() || nombre.equals("null")) {
                                nombre = obj.optString("producto", "");
                            }
                            
                            // Si al final no encontramos nada, ponemos valor por defecto
                            if (nombre.isEmpty() || nombre.equals("null")) {
                                nombre = "Sin nombre";
                            }

                            p.setProducto(nombre);
                            
                            // Precio y otros campos
                            p.setPrecio(obj.optDouble("precio", obj.optDouble("Precio", 0.0)));
                            p.setUnidadMedida(obj.optString("unidadMedida", obj.optString("UnidadMedida", "ND")));
                            p.setCategoria(obj.optString("categoria", obj.optString("Categoria", "ND")));
                            
                            tempList.add(p);
                        }
                        
                        runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                listaProductos = tempList;
                                ProductAdapter adapter = new ProductAdapter(MainActivity.this, listaProductos);
                                listView.setAdapter(adapter);
                            }
                        });
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                    final String errorMsg = e.getMessage();
                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            Toast.makeText(MainActivity.this, "Error: " + errorMsg, Toast.LENGTH_SHORT).show();
                        }
                    });
                }
            }
        }).start();
    }
}