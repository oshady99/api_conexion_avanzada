package com.example.ap_conexion_avanzada;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import java.util.List;

public class ProductAdapter extends ArrayAdapter<Producto> {
    public ProductAdapter(Context context, List<Producto> products) {
        super(context, 0, products);
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {

        if (convertView == null) {
            convertView = LayoutInflater.from(getContext())
                    .inflate(R.layout.item_producto, parent, false);
        }
        Producto p = getItem(position);
        TextView txtProducto = convertView.findViewById(R.id.txtProducto);
        TextView txtPrecio = convertView.findViewById(R.id.txtPrecio);
        txtProducto.setText(p.getProducto());
        txtPrecio.setText("Precio: " + p.getPrecio() + "Bs");
        return convertView;


    }
}