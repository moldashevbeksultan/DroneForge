package com.example.droneforge.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

import com.example.droneforge.R;
import com.example.droneforge.model.FlightLog;
import com.example.droneforge.utils.LanguageManager;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class FlightLogAdapter extends BaseAdapter {

    private final LayoutInflater inflater;
    private final Context context;
    private final List<FlightLog> flightLogs = new ArrayList<>();
    private final Map<Long, String> buildNames = new HashMap<>();

    public FlightLogAdapter(Context context) {
        this.context = context;
        inflater = LayoutInflater.from(context);
    }

    public void setData(List<FlightLog> logs, Map<Long, String> builds) {
        flightLogs.clear();
        flightLogs.addAll(logs);
        buildNames.clear();
        buildNames.putAll(builds);
        notifyDataSetChanged();
    }

    @Override
    public int getCount() {
        return flightLogs.size();
    }

    @Override
    public FlightLog getItem(int position) {
        return flightLogs.get(position);
    }

    @Override
    public long getItemId(int position) {
        return getItem(position).getId();
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        ViewHolder holder;
        if (convertView == null) {
            convertView = inflater.inflate(R.layout.item_flight_log, parent, false);
            holder = new ViewHolder(
                    convertView.findViewById(R.id.textFlightLogPrimary),
                    convertView.findViewById(R.id.textFlightLogSecondary));
            convertView.setTag(holder);
        } else {
            holder = (ViewHolder) convertView.getTag();
        }

        FlightLog flightLog = getItem(position);
        holder.primary.setText(LanguageManager.getString(context,
                R.string.flight_log_primary,
                position + 1,
                flightLog.getPilotName(),
                flightLog.getScore()));

        String buildName;
        if (flightLog.getBuildId() <= 0) {
            buildName = context.getString(R.string.game_without_build);
        } else {
            buildName = buildNames.get(flightLog.getBuildId());
            if (buildName == null) {
                buildName = LanguageManager.getString(context,
                        R.string.flight_log_deleted_build, flightLog.getBuildId());
            }
        }
        holder.secondary.setText(LanguageManager.getString(
                context,
                R.string.flight_log_secondary,
                LanguageManager.formatStoredDateTime(context, flightLog.getPlayedAt()),
                buildName));
        return convertView;
    }

    private static class ViewHolder {
        private final TextView primary;
        private final TextView secondary;

        private ViewHolder(TextView primary, TextView secondary) {
            this.primary = primary;
            this.secondary = secondary;
        }
    }
}
