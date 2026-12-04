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
    public int compare(Patient p1, Patient p2) {
        int bySeverity = Integer.compare(p2.getAgedSeverity(), p1.getAgedSeverity());
        if (bySeverity != 0) return bySeverity;
        int byArrival = Long.compare(p1.getArrivalEpoch(), p2.getArrivalEpoch());
        if (byArrival != 0) return byArrival;
        return p1.getId().compareTo(p2.getId());
    }

    // Nothing required in this file.
    // EXTRA CREDIT (optional): a weighted comparator (severity x minutes waited)
    // compared against this default order.
}
