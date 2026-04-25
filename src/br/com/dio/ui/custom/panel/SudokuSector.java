package br.com.dio.ui.custom.panel;

import java.awt.Dimension;
import java.util.List;

import javax.swing.JPanel;
import javax.swing.border.LineBorder;

import br.com.dio.ui.custom.input.NumberText;

import java.awt.Color;

public class SudokuSector extends JPanel {
    public SudokuSector(final List<NumberText> textField) {
        var dimension = new Dimension(170, 170);
        this.setSize(dimension);
        this.setPreferredSize(dimension);
        this.setBorder(new LineBorder(Color.BLACK, 2, true));
        this.setVisible(true);
        textField.forEach(this::add);
    }
}
