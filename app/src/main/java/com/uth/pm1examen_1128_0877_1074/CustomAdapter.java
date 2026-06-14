package com.uth.pm1examen_1128_0877_1074;

import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.util.Base64;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.Filter;
import android.widget.Filterable;
import android.widget.ImageView;
import android.widget.TextView;

import com.google.android.material.card.MaterialCardView;
import com.uth.pm1examen_1128_0877_1074.Models.Contacto;

import java.util.ArrayList;
import java.util.List;

public class CustomAdapter extends BaseAdapter implements Filterable {
    private Context context;
    private List<Contacto> listaOriginal;
    private List<Contacto> listaFiltrada;
    private int selectedPosition = -1;
    private OnContactoClickListener listener;

    public interface OnContactoClickListener {
        void onSelect(Contacto contacto, int position);
        void onCall(Contacto contacto);
    }

    public CustomAdapter(Context context, List<Contacto> lista, OnContactoClickListener listener) {
        this.context = context;
        this.listaOriginal = lista;
        this.listaFiltrada = lista;
        this.listener = listener;
    }

    public void setSelectedPosition(int position) {
        this.selectedPosition = position;
        notifyDataSetChanged();
    }

    @Override
    public int getCount() {
        return listaFiltrada.size();
    }

    @Override
    public Object getItem(int position) {
        return listaFiltrada.get(position);
    }

    @Override
    public long getItemId(int position) {
        return listaFiltrada.get(position).getId();
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(context).inflate(R.layout.contacto_row, parent, false);
        }

        Contacto contacto = listaFiltrada.get(position);
        MaterialCardView card = (MaterialCardView) convertView;

        TextView lblNombre = convertView.findViewById(R.id.lblNombre);
        TextView lblTelefono = convertView.findViewById(R.id.lblTelefono);
        TextView lblPais = convertView.findViewById(R.id.lblPais);
        TextView lblNota = convertView.findViewById(R.id.lblNota);
        ImageView imgRow = convertView.findViewById(R.id.imgRow);
        View btnCallRow = convertView.findViewById(R.id.btnCallRow);

        lblNombre.setText(contacto.getNombre());
        lblTelefono.setText(contacto.getTelefono());
        lblPais.setText(contacto.getPais());
        lblNota.setText(contacto.getNota());

        if (selectedPosition == position) {
            card.setStrokeColor(context.getResources().getColor(R.color.primary));
            card.setStrokeWidth(6);
            card.setCardElevation(12);
        } else {
            card.setStrokeColor(context.getResources().getColor(R.color.divider));
            card.setStrokeWidth(1);
            card.setCardElevation(2);
        }

        card.setOnClickListener(v -> {
            if (listener != null) {
                listener.onSelect(contacto, position);
            }
        });

        btnCallRow.setOnClickListener(v -> {
            if (listener != null) {
                listener.onCall(contacto);
            }
        });

        if (contacto.getImagenBase64() != null && !contacto.getImagenBase64().isEmpty()) {
            try {
                byte[] decodedString = Base64.decode(contacto.getImagenBase64(), Base64.DEFAULT);
                Bitmap decodedByte = BitmapFactory.decodeByteArray(decodedString, 0, decodedString.length);
                imgRow.setImageBitmap(decodedByte);
            } catch (Exception e) {
                imgRow.setImageResource(android.R.drawable.ic_menu_camera);
            }
        } else {
            imgRow.setImageResource(android.R.drawable.ic_menu_camera);
        }

        return convertView;
    }

    @Override
    public Filter getFilter() {
        return new Filter() {
            @Override
            protected FilterResults performFiltering(CharSequence constraint) {
                String charString = constraint.toString();
                if (charString.isEmpty()) {
                    listaFiltrada = listaOriginal;
                } else {
                    List<Contacto> filteredList = new ArrayList<>();
                    for (Contacto row : listaOriginal) {
                        if (row.getNombre().toLowerCase().contains(charString.toLowerCase())) {
                            filteredList.add(row);
                        }
                    }
                    listaFiltrada = filteredList;
                }

                FilterResults filterResults = new FilterResults();
                filterResults.values = listaFiltrada;
                return filterResults;
            }

            @Override
            protected void publishResults(CharSequence constraint, FilterResults results) {
                listaFiltrada = (ArrayList<Contacto>) results.values;
                notifyDataSetChanged();
            }
        };
    }
}