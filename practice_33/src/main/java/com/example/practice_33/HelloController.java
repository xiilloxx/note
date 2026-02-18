package com.example.practice_33;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.FileChooser;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.print.PrinterJob;
import javafx.scene.text.Text;

import java.io.*;

public class HelloController {

    @FXML
    private TextArea textArea;

    private File currentFile;

    public void NewFile() {
        textArea.clear();
        currentFile = null;
    }

    public void OpenFile() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Открыть файл");
        File file = fileChooser.showOpenDialog(null);
        if (file != null) {
            try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
                textArea.setText(reader.lines().reduce("", (a, b) -> a + "\n" + b));
                currentFile = file;
            } catch (IOException e) {
                showAlert("Ошибка открытия файла");
            }
        }
    }

    public void SaveFile() {
        if (currentFile != null) {
            saveToFile(currentFile);
        } else {
            SaveAsFile();
        }
    }

    public void SaveAsFile() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Сохранить файл как...");
        File file = fileChooser.showSaveDialog(null);
        if (file != null) {
            saveToFile(file);
            currentFile = file;
        }
    }

    private void saveToFile(File file) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(file))) {
            writer.write(textArea.getText());
        } catch (IOException e) {
            showAlert("Ошибка сохранения файла");
        }
    }

    public void Print() {
        PrinterJob job = PrinterJob.createPrinterJob();
        if (job != null && job.showPrintDialog(null)) {
            job.printPage(new Text(textArea.getText()));
            job.endJob();
        }
    }

    public void Exit() {
        System.exit(0);
    }

    public void Undo() {
        textArea.undo();
    }

    public void Cut() {
        textArea.cut();
    }

    public void Copy() {
        textArea.copy();
    }

    public void Paste() {
        textArea.paste();
    }

    public void Delete() {
        textArea.replaceSelection("");
    }

    public void SelectAll() {
        textArea.selectAll();
    }

    public void ChangeTextColor() {

        Dialog<Color> dialog = new Dialog<>();
        dialog.setTitle("Выбор цвета текста");
        dialog.setHeaderText("Выберите цвет текста");

        ColorPicker colorPicker = new ColorPicker();
        dialog.getDialogPane().setContent(colorPicker);

        ButtonType okButtonType = new ButtonType("ОК", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(okButtonType, ButtonType.CANCEL);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == okButtonType) {
                return colorPicker.getValue();
            }
            return null;
        });

        dialog.showAndWait().ifPresent(color -> {
            textArea.setStyle("-fx-text-fill: " + toRgbString(color) + ";");
        });


    }

    public void ChangeTextSize() {

        Dialog<Integer> dialog = new Dialog<>();
        dialog.setTitle("Выбор размера текста");
        dialog.setHeaderText("Выберите размер текста");

        ComboBox<Integer> fontSizeBox = new ComboBox<>();
        fontSizeBox.getItems().addAll(10, 12, 14, 16, 18, 20, 22, 24, 28, 32);
        fontSizeBox.setValue((int) textArea.getFont().getSize()); // текущий размер

        dialog.getDialogPane().setContent(fontSizeBox);

        ButtonType okButtonType = new ButtonType("ОК", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(okButtonType, ButtonType.CANCEL);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == okButtonType) {
                return fontSizeBox.getValue();
            }
            return null;
        });

        dialog.showAndWait().ifPresent(size -> {
            textArea.setFont(Font.font(size));
        });


    }

    public void About() {
        showAlert("Простой блокнот. Автор: Константин");
    }

    private void showAlert(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private String toRgbString(Color c) {
        return "rgb(" + (int)(c.getRed()*255) + "," + (int)(c.getGreen()*255) + "," + (int)(c.getBlue()*255) + ")";
    }
}