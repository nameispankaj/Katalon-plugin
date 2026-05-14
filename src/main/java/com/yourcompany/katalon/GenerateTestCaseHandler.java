package com.yourcompany.katalon;

import org.eclipse.core.commands.AbstractHandler;
import org.eclipse.core.commands.ExecutionEvent;
import org.eclipse.core.commands.ExecutionException;
import org.eclipse.jface.dialogs.InputDialog;
import org.eclipse.ui.handlers.HandlerUtil;

public class GenerateTestCaseHandler extends AbstractHandler {
    @Override
    public Object execute(ExecutionEvent event) throws ExecutionException {
        var shell = HandlerUtil.getActiveShell(event);
        var dialog = new InputDialog(shell, "Create Test Case from URL",
                "Enter scenario URL:", "", null);
        if (dialog.open() == InputDialog.OK) {
            String url = dialog.getValue();
            try {
                new UrlToTestCaseGenerator().generateFromUrl(url);
            } catch (Exception e) {
                throw new ExecutionException("Failed to generate test case", e);
            }
        }
        return null;
    }
}