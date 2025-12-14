package com.chouaibsaad.findmyfreind;

import android.content.Context;
import android.graphics.drawable.GradientDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

import com.google.android.material.card.MaterialCardView;

import java.util.ArrayList;

/**
 * Custom adapter for displaying location cards in a ListView with a modern,
 * professional design featuring avatar initials, formatted coordinates, and
 * color-coded user badges.
 */
public class LocationAdapter extends BaseAdapter {

    private Context context;
    private ArrayList<Position> positions;
    private LayoutInflater inflater;
    private OnItemClickListener clickListener;
    private OnLongPressListener longPressListener;

    // Interface for click callbacks
    public interface OnItemClickListener {
        void onItemClick(Position position);
    }

    // Interface for long-press callbacks
    public interface OnLongPressListener {
        void onLongPress(Position position, int index);
    }

    // Array of vibrant colors for avatar backgrounds
    public static final int[] AVATAR_COLORS = {
            0xFF1E88E5, // Blue
            0xFF43A047, // Green
            0xFFE53935, // Red
            0xFF8E24AA, // Purple
            0xFFFF6F00, // Orange
            0xFF00ACC1, // Cyan
            0xFFFB8C00, // Amber
            0xFF5E35B1, // Deep Purple
            0xFF00897B, // Teal
            0xFFD81B60 // Pink
    };

    public LocationAdapter(Context context, ArrayList<Position> positions) {
        this.context = context;
        this.positions = positions;
        this.inflater = LayoutInflater.from(context);
    }

    public void setOnItemClickListener(OnItemClickListener listener) {
        this.clickListener = listener;
    }

    public void setOnLongPressListener(OnLongPressListener listener) {
        this.longPressListener = listener;
    }

    @Override
    public int getCount() {
        return positions != null ? positions.size() : 0;
    }

    @Override
    public Position getItem(int position) {
        return positions != null ? positions.get(position) : null;
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        ViewHolder holder;

        if (convertView == null) {
            convertView = inflater.inflate(R.layout.item_location_card, parent, false);
            holder = new ViewHolder();
            holder.cardView = convertView.findViewById(R.id.cardView);
            holder.tvInitial = convertView.findViewById(R.id.tvInitial);
            holder.avatarBackground = convertView.findViewById(R.id.avatarBackground);
            holder.tvPseudo = convertView.findViewById(R.id.tvPseudo);
            holder.tvNumero = convertView.findViewById(R.id.tvNumero);
            holder.tvCoordinates = convertView.findViewById(R.id.tvCoordinates);
            convertView.setTag(holder);
        } else {
            holder = (ViewHolder) convertView.getTag();
        }

        Position pos = getItem(position);
        if (pos != null) {
            // Set the initial letter from pseudo
            String pseudo = pos.pseudo != null && !pos.pseudo.isEmpty()
                    ? pos.pseudo
                    : "?";
            holder.tvInitial.setText(pseudo.substring(0, 1).toUpperCase());

            // Set avatar background color based on position/name
            int colorIndex = Math.abs(pseudo.hashCode()) % AVATAR_COLORS.length;
            GradientDrawable bgDrawable = (GradientDrawable) holder.avatarBackground.getBackground();
            if (bgDrawable != null) {
                bgDrawable.setColor(AVATAR_COLORS[colorIndex]);
            }

            // Set pseudo (capitalize first letter)
            String displayName = capitalizeFirst(pseudo);
            holder.tvPseudo.setText(displayName);

            // Set phone number
            String numero = pos.numero != null ? pos.numero : "N/A";
            holder.tvNumero.setText(formatPhoneNumber(numero));

            // Set coordinates with formatting
            String latitude = pos.latitude != null ? pos.latitude : "0.0";
            String longitude = pos.longitude != null ? pos.longitude : "0.0";
            holder.tvCoordinates.setText(formatCoordinates(latitude, longitude));

            // Set click listener on the card for ripple effect + click handling
            holder.cardView.setOnClickListener(v -> {
                if (clickListener != null) {
                    clickListener.onItemClick(pos);
                }
            });

            // Set long-press listener for context menu
            final int index = position;
            holder.cardView.setOnLongClickListener(v -> {
                if (longPressListener != null) {
                    longPressListener.onLongPress(pos, index);
                }
                return true; // Consume the event
            });
        }

        return convertView;
    }

    /**
     * ViewHolder pattern for efficient list scrolling
     */
    private static class ViewHolder {
        MaterialCardView cardView;
        TextView tvInitial;
        View avatarBackground;
        TextView tvPseudo;
        TextView tvNumero;
        TextView tvCoordinates;
    }

    /**
     * Get color for a pseudo name
     */
    public static int getColorForPseudo(String pseudo) {
        if (pseudo == null || pseudo.isEmpty()) {
            return AVATAR_COLORS[0];
        }
        int colorIndex = Math.abs(pseudo.hashCode()) % AVATAR_COLORS.length;
        return AVATAR_COLORS[colorIndex];
    }

    /**
     * Capitalize the first letter of a string
     */
    private String capitalizeFirst(String text) {
        if (text == null || text.isEmpty())
            return text;
        return text.substring(0, 1).toUpperCase() + text.substring(1).toLowerCase();
    }

    /**
     * Format phone number for display (add spaces for readability)
     */
    private String formatPhoneNumber(String phone) {
        if (phone == null || phone.isEmpty())
            return "N/A";
        // If it starts with +, keep the format
        if (phone.startsWith("+") && phone.length() > 4) {
            return phone; // Keep international format as-is
        }
        return phone;
    }

    /**
     * Format coordinates to a clean display format
     */
    private String formatCoordinates(String lat, String lng) {
        try {
            double latitude = Double.parseDouble(lat);
            double longitude = Double.parseDouble(lng);
            return String.format("%.5f, %.5f", latitude, longitude);
        } catch (NumberFormatException e) {
            return lat + ", " + lng;
        }
    }

    /**
     * Update the adapter with new data
     */
    public void updateData(ArrayList<Position> newPositions) {
        this.positions = newPositions;
        notifyDataSetChanged();
    }

    /**
     * Remove item at position and refresh
     */
    public void removeItem(int index) {
        if (positions != null && index >= 0 && index < positions.size()) {
            positions.remove(index);
            notifyDataSetChanged();
        }
    }

    /**
     * Update item at position
     */
    public void updateItem(int index, Position updatedPosition) {
        if (positions != null && index >= 0 && index < positions.size()) {
            positions.set(index, updatedPosition);
            notifyDataSetChanged();
        }
    }
}
