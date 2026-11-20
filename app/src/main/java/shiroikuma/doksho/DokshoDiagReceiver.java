package shiroikuma.doksho;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.widget.Toast;

import com.foobnix.pdf.info.R;

/** The Diagnostics notification's two buttons: Mark and Turn all off. Not exported. */
public class DokshoDiagReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {
        String action = intent == null ? null : intent.getAction();
        if (DokshoDiag.ACTION_MARK.equals(action)) {
            int n = DokshoDiag.mark("notification");
            if (n > 0) Toast.makeText(context, context.getString(R.string.doksho_diag_marked, n), Toast.LENGTH_SHORT).show();
        } else if (DokshoDiag.ACTION_ALL_OFF.equals(action)) {
            DokshoDiag.allOff(context);
        }
    }
}
