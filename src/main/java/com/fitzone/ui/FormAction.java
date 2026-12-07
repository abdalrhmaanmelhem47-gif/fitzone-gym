package com.fitzone.ui;

/** The work done when the user presses a form's button; returns the success message. */
@FunctionalInterface
public interface FormAction {
    String run(FormValues values);
}
