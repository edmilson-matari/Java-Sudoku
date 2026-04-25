package br.com.dio.ui.custom.screen;

import java.awt.Dimension;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;

import br.com.dio.models.Space;
import br.com.dio.service.BoardService;
import br.com.dio.service.EventEnum;
import br.com.dio.service.NotifierService;
import br.com.dio.ui.custom.frame.MainFrame;
import br.com.dio.ui.custom.input.NumberText;
import br.com.dio.ui.custom.panel.MainPanel;
import br.com.dio.ui.custom.panel.SudokuSector;
import br.com.dio.ui.custom.button.CheckGameStatusButton;
import br.com.dio.ui.custom.button.FinishGameButton;
import br.com.dio.ui.custom.button.ResetButton;

public class MainScreen {
   private final static Dimension dimension = new Dimension(600, 600);
   private final BoardService boardService;
   private final NotifierService notifierService;
   private JButton finishGameBtn;
   private JButton resetGameBtn;
   private JButton checkGameStatusBtn;

   public MainScreen(final Map<String, String> gameConfig) {
        this.boardService = new BoardService(gameConfig);
        this.notifierService = new NotifierService();
   }

   public void buildMainScreen() {
        JPanel mainPanel = new MainPanel(dimension);
        JFrame mainFrame = new MainFrame(dimension, mainPanel);
        for (int r = 0; r < 9; r += 3) {
          var endRow = r + 2;
          for (int c = 0; c < 9; c += 3) {
               var endCol = c + 2;
               var spaces = getSpacesFromSector(boardService.getSpaces(), c, endCol, r, endRow);
               JPanel sector = generateSection(spaces);
               mainPanel.add(sector);
          }
        }
        addResetButton(mainPanel);
        addGameStatusButton(mainPanel);
        addFinishGameButton(mainPanel);
        mainFrame.revalidate();
        mainFrame.repaint();
   }

   private List<Space> getSpacesFromSector(List<List<Space>> spaces, final int initCol, final int endcol, final int initRow, final int endRow) {
     List<Space> spaceSector = new ArrayList<>();
     for (int r = initRow; r <= endRow; r++) {
          for (int c = initCol; c <= endcol; c++) {
               spaceSector.add(spaces.get(c).get(r));
          }
     }
     return spaceSector;
   }

   private JPanel generateSection(final List<Space> spaces) {
     List<NumberText> fields = new ArrayList<>(spaces.stream().map(NumberText::new).toList());
     fields.forEach(t -> notifierService.subscriber(EventEnum.CLEAR_SPACE, t));
     return new SudokuSector(fields);
   }

   private void addFinishGameButton(final JPanel panel) {
     finishGameBtn = new FinishGameButton(e -> {
          if (boardService.gameIsFinished()) {
               JOptionPane.showMessageDialog(null, "Congrats! You finished the game");
               resetGameBtn.setEnabled(false);
               checkGameStatusBtn.setEnabled(false);
               finishGameBtn.setEnabled(false);
          }
          else {
               JOptionPane.showConfirmDialog(null, "Your game have some inconsistences, adjust it and tryi again");
          }
     });
     panel.add(finishGameBtn);
   }

   private void addResetButton(final JPanel panel) {
        resetGameBtn = new ResetButton(e -> {
            var dialogResult = JOptionPane.showConfirmDialog(null,
                              "Do you want reset the game?: ",
                              "Reset Game",
                              JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
           if (dialogResult == 0) {
               boardService.reset();
               notifierService.notify(EventEnum.CLEAR_SPACE);
           }    
        });
        panel.add(resetGameBtn);
   }
   
   private void addGameStatusButton(final JPanel panel) {
     checkGameStatusBtn = new CheckGameStatusButton(e -> {
          var hasHerrors = boardService.hasErrors();
          var gameStatus = boardService.getStatus();
          var message = switch (gameStatus) {
               case NON_STARTED -> "Game not started";
               case INCOMPLETE -> "Game incomplete";
               case COMPLETE -> "Game completed";
          };
          message += hasHerrors ? " and has errors" : " and doesn't have errors";
          JOptionPane.showMessageDialog(null, message);
     });
     panel.add(checkGameStatusBtn);
   }

}
