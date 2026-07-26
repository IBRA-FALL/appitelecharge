package com.ibra.service;

import com.ibra.model.VideoInfo;
import com.ibra.model.FormatVideo;
import com.ibra.util.ToolExtractor;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;

public class DownloadService {


    public VideoInfo analyser(String url) {

        String titre = "";
        String auteur = "";
        String duree = "";
        String miniature = "";

        List<FormatVideo> formats = new ArrayList<>();

        try {

            ProcessBuilder pb = new ProcessBuilder(
                    ToolExtractor.getYtDlp(),
                    "--print",
                    "%(title)s|%(uploader)s|%(duration_string)s|%(thumbnail)s",
                    url
            );


            Process process = pb.start();


            BufferedReader reader =
                    new BufferedReader(
                            new InputStreamReader(
                                    process.getInputStream()
                            )
                    );


            String ligne = reader.readLine();


            if (ligne != null) {

                String[] infos = ligne.split("\\|");

                if(infos.length >= 4){

                    titre = infos[0];
                    auteur = infos[1];
                    duree = infos[2];
                    miniature = infos[3];

                }

            }


            process.waitFor();


            // Récupération des formats

            ProcessBuilder formatsProcess = new ProcessBuilder(
                    ToolExtractor.getYtDlp(),
                    "-F",
                    url
            );


            Process p2 = formatsProcess.start();


            BufferedReader reader2 =
                    new BufferedReader(
                            new InputStreamReader(
                                    p2.getInputStream()
                            )
                    );


            String ligneFormat;


            while((ligneFormat = reader2.readLine()) != null){


                String[] morceaux =
                        ligneFormat.trim().split("\\s+");


                if(morceaux.length > 3){


                    String id = morceaux[0];


                    if(id.matches("\\d+")
                            && ligneFormat.contains("mp4")){


                        String nom =
                                ligneFormat.substring(
                                        ligneFormat.indexOf("mp4")
                                );


                        formats.add(
                                new FormatVideo(
                                        id,
                                        nom
                                )
                        );

                    }

                }

            }


            p2.waitFor();


        } catch(Exception e){

            e.printStackTrace();

        }


        return new VideoInfo(
                titre,
                auteur,
                duree,
                miniature,
                formats
        );

    }



    public void telecharger(String url,
                            String dossier,
                            String format) {


        try {


            ProcessBuilder pb;


            if(format.equals("MP3")){


                pb = new ProcessBuilder(

                        ToolExtractor.getYtDlp(),

                        "--ffmpeg-location",
                        ToolExtractor.getFfmpegDir(),

                        "-x",

                        "--audio-format",
                        "mp3",

                        "-o",
                        dossier + "/%(title)s.%(ext)s",

                        url
                );


            }else{


                pb = new ProcessBuilder(

                        ToolExtractor.getYtDlp(),

                        "--ffmpeg-location",
                        ToolExtractor.getFfmpegDir(),

                        "-f",
                        "bestvideo+bestaudio",

                        "--merge-output-format",
                        "mp4",

                        "-o",
                        dossier + "/%(title)s.%(ext)s",

                        url
                );


            }


            pb.inheritIO();


            Process process = pb.start();


            process.waitFor();



        }catch(Exception e){

            e.printStackTrace();

        }

    }

}