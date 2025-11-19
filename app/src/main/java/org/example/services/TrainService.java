package org.example.services;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.entities.Train;
import org.example.entities.User;

import java.io.File;
import java.io.IOException;
import java.lang.reflect.Type;
import java.util.List;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

public class TrainService
{
   List<Train> trainList;
    private static final ObjectMapper object_mapper = new ObjectMapper();
    private static final String TRAIN_PATH = "app/src/main/java/org/example/localDB/trains.json";
    private List<Train>loadTrains() throws IOException {
        File trains = new File(TRAIN_PATH);
        return object_mapper.readValue(trains, new TypeReference<List<Train>>(){});
    }
    public TrainService() throws IOException
    {
        trainList = loadTrains();
    }
    public void addTrain(Train newTrain) {
        Optional<Train> existingTrain= trainList.stream().filter(train -> train.getTrainId().equals(newTrain.getTrainId())
        ).findFirst();
        if(existingTrain.isPresent()) {
            updateTrain(newTrain);
        }else {
            trainList.add(newTrain);
            saveToFile();
        }
    }
    public void updateTrain(Train newTrain) {
        OptionalInt index = IntStream.range(0, trainList.size())
                .filter(i->trainList.get(i).getTrainId().equalsIgnoreCase(newTrain.getTrainId())).findFirst();
        if(index.isPresent()) {
            trainList.set(index.getAsInt(),newTrain);
            saveToFile();
        }else {
            addTrain(newTrain);
        }
    }
    public void saveToFile() {
        try{
            File file = new File(TRAIN_PATH);
            object_mapper.writeValue(file,trainList);
        }catch(IOException e) {
            System.out.println("Something went wrong"+ e);
            return ;
        }
    }
    public List<Train> searchTrains(String source, String destination) {
        return trainList.stream().filter(train -> validTrain(train,source,destination)).collect(Collectors.toList());
    }
    public boolean validTrain(Train train, String source, String destination) {
        List<String> Stations = train.getStations();
        int sourceIdx = Stations.indexOf(source);
        int destIdx = Stations.indexOf(destination);
        return sourceIdx != -1 && destIdx != -1 && sourceIdx < destIdx;
    }
}
