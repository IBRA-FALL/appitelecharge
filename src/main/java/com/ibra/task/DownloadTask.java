package com.ibra.task;

import javafx.concurrent.Task;
import com.ibra.util.ToolExtractor;
import java.io.BufferedReader;
import java.io.InputStreamReader;

public class DownloadTask extends Task<Void> {

    private final String url;
    private final String dossier;
    private final String format;
    private final String qualite;
    private Process process;

    public DownloadTask(String url,
                 String dossier,
                 String format,
                 String qualite) {
        this.url = url;
        this.dossier = dossier;
        this.format = format;
        this.qualite = qualite;
    }

    @Override
    protected Void call() throws Exception {
        String ytDlp = ToolExtractor.getYtDlp();
        String ffmpeg = ToolExtractor.getFfmpegDir();

        ProcessBuilder pb;

        if (format.equals("MP3")) {

            pb = new ProcessBuilder(
                    ytDlp,
                    "--ffmpeg-location", ffmpeg,
                    "-x",
                    "--audio-format", "mp3",
                    "-o", dossier + "/%(title)s.%(ext)s",
                    url
            );

        } else {
            pb = new ProcessBuilder(
                    ytDlp,
                    "--ffmpeg-location", ffmpeg,
                    "-f",
                    qualite + "+bestaudio",
                    "--merge-output-format", "mp4",
                    "-o",
                    dossier + "/%(title)s.%(ext)s",
                    url
            );

        }

        pb.redirectErrorStream(true);

        process = pb.start();

        BufferedReader reader =
                new BufferedReader(
                        new InputStreamReader(process.getInputStream())
                );

        String ligne;

        while ((ligne = reader.readLine()) != null) {


            if (isCancelled()) {

                break;

            }

            System.out.println(ligne);


            if (ligne.contains("[download]")
                    && ligne.contains("%")) {


                try {


                    // Récupération du pourcentage

                    String pourcentage = ligne.substring(
                            ligne.indexOf("]") + 1,
                            ligne.indexOf("%")
                    ).trim();


                    double progression =
                            Double.parseDouble(pourcentage);


                    updateProgress(
                            progression,
                            100
                    );


                    String vitesse = "";

                    String eta = "";


                    // Recherche vitesse

                    if (ligne.contains("at")) {

                        int debut =
                                ligne.indexOf("at") + 3;

                        int fin =
                                ligne.indexOf(" ETA");


                        if(fin > debut) {

                            vitesse =
                                    ligne.substring(
                                            debut,
                                            fin
                                    ).trim();

                        }

                    }


                    // Recherche temps restant

                    if(ligne.contains("ETA")) {

                        int debut =
                                ligne.indexOf("ETA") + 4;


                        eta =
                                ligne.substring(
                                        debut
                                ).trim();

                    }


                    updateMessage(

                            "Téléchargement : "
                                    + pourcentage
                                    + "%   |   Vitesse : "
                                    + vitesse
                                    + "   |   Restant : "
                                    + eta

                    );


                } catch(Exception ignored) {

                }

            }

        }
        int exitCode = process.waitFor();

        if(exitCode == 0){

            updateProgress(100,100);
            updateMessage("Téléchargement terminé.");

        }else{

            updateMessage("Erreur pendant le téléchargement.");

        }

        return null;
    }
    public void annuler() {

        if (process != null) {

            try {

                // Arrêter yt-dlp
                process.destroyForcibly();


                // Arrêter aussi les processus enfants (ffmpeg)
                process.descendants()
                        .forEach(p -> p.destroyForcibly());


                updateMessage("Téléchargement annulé.");

            } catch (Exception e) {

                e.printStackTrace();

            }

        }


        cancel();

    }

}