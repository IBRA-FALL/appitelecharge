package com.ibra;

import com.ibra.model.FormatVideo;
import com.ibra.model.VideoInfo;
import com.ibra.service.DownloadService;
import com.ibra.task.DownloadTask;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.DirectoryChooser;
import javafx.stage.Stage;
import javafx.event.ActionEvent;

import java.io.File;


public class Controller {


    @FXML
    private TextField urlField;

    @FXML
    private Label lblTitre;

    @FXML
    private Label lblAuteur;

    @FXML
    private Label lblDuree;

    @FXML
    private ComboBox<FormatVideo> qualiteBox;

    @FXML
    private RadioButton mp4;

    @FXML
    private RadioButton mp3;

    @FXML
    private TextField destination;

    @FXML
    private ProgressBar progressBar;

    @FXML
    private Label lblProgress;


    private final DownloadService service = new DownloadService();

    private DownloadTask currentTask;



    @FXML
    public void analyser(ActionEvent event) {


        String url = urlField.getText();


        if(url.isEmpty()){

            new Alert(
                    Alert.AlertType.WARNING,
                    "Veuillez saisir un lien YouTube."
            ).show();

            return;
        }


        VideoInfo info = service.analyser(url);


        // Formats disponibles

        qualiteBox.getItems().clear();

        qualiteBox.getItems()
                .addAll(info.getFormats());


        if(!qualiteBox.getItems().isEmpty()){

            qualiteBox.getSelectionModel()
                    .selectFirst();

        }



        lblTitre.setText(
                "Titre : " + info.getTitre()
        );


        lblAuteur.setText(
                "Auteur : " + info.getAuteur()
        );


        lblDuree.setText(
                "Durée : " + info.getDuree()
        );


    }





    @FXML
    public void choisirDossier(ActionEvent event){


        DirectoryChooser chooser =
                new DirectoryChooser();


        Stage stage =
                (Stage) destination.getScene()
                        .getWindow();



        File dossier =
                chooser.showDialog(stage);



        if(dossier != null){

            destination.setText(
                    dossier.getAbsolutePath()
            );

        }

    }
    @FXML
    public void initialize() {

        ToggleGroup group = new ToggleGroup();

        mp4.setToggleGroup(group);
        mp3.setToggleGroup(group);

        mp4.setSelected(true);
    }



    @FXML
    private Button annuler;

    @FXML
    public void telecharger(ActionEvent event){



        FormatVideo formatChoisi =
                qualiteBox.getSelectionModel()
                        .getSelectedItem();



        if(formatChoisi == null){

            new Alert(
                    Alert.AlertType.WARNING,
                    "Choisissez une qualité."
            ).show();

            return;
        }



        String url =
                urlField.getText();



        String dossier =
                destination.getText();



        if(url.isEmpty() || dossier.isEmpty()){

            new Alert(
                    Alert.AlertType.WARNING,
                    "URL ou dossier manquant."
            ).show();

            return;
        }




        String type =
                mp3.isSelected()
                        ? "MP3"
                        : "MP4";



        currentTask =
                new DownloadTask(
                        url,
                        dossier,
                        type,
                        formatChoisi.getId()
                );



        progressBar.progressProperty()
                .bind(
                        currentTask.progressProperty()
                );



        currentTask.messageProperty()
                .addListener(
                        (obs,oldValue,newValue)->{

                            Platform.runLater(
                                    () ->
                                            lblProgress.setText(newValue)
                            );

                        }
                );



        currentTask.setOnSucceeded(e->{


            progressBar.progressProperty()
                    .unbind();


            progressBar.setProgress(1);


            new Alert(
                    Alert.AlertType.INFORMATION,
                    "Téléchargement terminé."
            ).show();


        });




        currentTask.setOnFailed(e->{


            progressBar.progressProperty()
                    .unbind();


            new Alert(
                    Alert.AlertType.ERROR,
                    "Erreur téléchargement."
            ).show();


        });




        Thread thread =
                new Thread(currentTask);


        thread.setDaemon(true);

        thread.start();


    }







    @FXML
    public void annuler(ActionEvent event){


        if(currentTask != null){

            currentTask.annuler();

        }


    }

}