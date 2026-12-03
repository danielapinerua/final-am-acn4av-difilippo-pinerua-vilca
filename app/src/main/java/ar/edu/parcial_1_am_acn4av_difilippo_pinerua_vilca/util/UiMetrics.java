package ar.edu.parcial_1_am_acn4av_difilippo_pinerua_vilca.util;

import android.content.Context;
import android.util.TypedValue;
import android.widget.TextView;

import androidx.annotation.DimenRes;

/**
 * Centralizes the conversion from dimension resources to pixels so no view
 * code hardcodes dp or sp values.
 */
public final class UiMetrics {

    private UiMetrics() {
    }

    public static int px(Context context, @DimenRes int dimenRes) {
        return context.getResources().getDimensionPixelSize(dimenRes);
    }

    public static void setTextSize(TextView view, @DimenRes int dimenRes) {
        view.setTextSize(
                TypedValue.COMPLEX_UNIT_PX,
                view.getResources().getDimension(dimenRes)
        );
    }
}
