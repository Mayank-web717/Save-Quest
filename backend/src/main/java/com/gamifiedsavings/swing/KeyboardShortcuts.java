package com.gamifiedsavings.swing;

import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import javax.swing.AbstractAction;
import javax.swing.JComponent;
import javax.swing.KeyStroke;

/**
 * Utility class for managing keyboard shortcuts
 */
public class KeyboardShortcuts {
    
    /**
     * Add keyboard shortcut to a component
     */
    public static void addShortcut(JComponent component, int keyCode, int modifiers, 
                                   String actionName, Runnable action) {
        KeyStroke keyStroke = KeyStroke.getKeyStroke(keyCode, modifiers);
        component.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(keyStroke, actionName);
        component.getActionMap().put(actionName, new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                action.run();
            }
        });
    }
    
    /**
     * Add Ctrl+N shortcut for "New" action
     */
    public static void addNewShortcut(JComponent component, Runnable action) {
        addShortcut(component, KeyEvent.VK_N, KeyEvent.CTRL_DOWN_MASK, "new", action);
    }
    
    /**
     * Add Ctrl+S shortcut for "Save" action
     */
    public static void addSaveShortcut(JComponent component, Runnable action) {
        addShortcut(component, KeyEvent.VK_S, KeyEvent.CTRL_DOWN_MASK, "save", action);
    }
    
    /**
     * Add Ctrl+R shortcut for "Refresh" action
     */
    public static void addRefreshShortcut(JComponent component, Runnable action) {
        addShortcut(component, KeyEvent.VK_R, KeyEvent.CTRL_DOWN_MASK, "refresh", action);
    }
    
    /**
     * Add F5 shortcut for "Refresh" action
     */
    public static void addF5RefreshShortcut(JComponent component, Runnable action) {
        addShortcut(component, KeyEvent.VK_F5, 0, "refresh_f5", action);
    }
    
    /**
     * Add Escape shortcut for "Cancel/Close" action
     */
    public static void addEscapeShortcut(JComponent component, Runnable action) {
        addShortcut(component, KeyEvent.VK_ESCAPE, 0, "escape", action);
    }
    
    /**
     * Add Enter shortcut for "Confirm" action
     */
    public static void addEnterShortcut(JComponent component, Runnable action) {
        addShortcut(component, KeyEvent.VK_ENTER, 0, "enter", action);
    }
}
