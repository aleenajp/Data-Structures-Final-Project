// =============================
// File: TriageComparator.java
// COSC 2351 Final Project: Hospital Patient Queue Management System
// =============================
import java.util.Comparator;

/**
 * Triage order: higher severity first, then earlier arrival,
 * then patient ID so the order is always well defined.
 */
public class TriageComparator implements Comparator<Patient> {
    @Override
    public int compare(Patient a, Patient b) {
        int bySeverity = Integer.compare(b.getSeverity(), a.getSeverity());
        if (bySeverity != 0) return bySeverity;
        int byArrival = Long.compare(a.getArrivalEpoch(), b.getArrivalEpoch());
        if (byArrival != 0) return byArrival;
        return a.getId().compareTo(b.getId());
    }

    // Nothing required in this file.
    // EXTRA CREDIT (optional): a weighted comparator (severity x minutes waited)
    // compared against this default order.
}
