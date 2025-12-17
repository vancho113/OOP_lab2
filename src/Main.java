import javax.xml.stream.*; // парсер xml
import javax.xml.stream.events.*;  // работа с xml
import java.io.*;
import java.nio.file.*;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        while (true) {
            System.out.println("Укажите путь к файлу для обработки или введите \"закрыть\", чтобы завершить процесс.");
            String filePath = scanner.nextLine();
            if (filePath.equals("закрыть")) break;
            Duplicates duplicates = new Duplicates();
            Floors floors = new Floors();
            choiceOfParsing(duplicates, floors, filePath);
            System.out.println("=========================================");
        }
    }

    public static void choiceOfParsing(Duplicates duplicates, Floors floors, String filePath) { // определяет тип файла и парсит его
        if (filePath.endsWith(".csv")) {
            boolean fl = false;
            long start = System.nanoTime();
            fl = parsingCsvFileAndOutput(filePath, duplicates, floors);
            long end = System.nanoTime();
            double durationInMilliseconds = 1.0 * (end - start) / 1000000;
            if (fl) {
                System.out.println("Время обработки csv файла = " + durationInMilliseconds + " миллисекунд");
            }
        }
        else if (filePath.endsWith(".xml")) {
            boolean fl = false;
            long start = System.nanoTime();
            fl = parsingXmlFileAndOutput(filePath, duplicates, floors);
            long end = System.nanoTime();
            double durationInMilliseconds = 1.0 * (end - start) / 1000000;
            if (fl) {
                System.out.println("Время обработки xml файл = " + durationInMilliseconds + "milliseconds");
            }
        }
    }

    public static boolean parsingCsvFileAndOutput(String filePath, Duplicates duplicates, Floors floors) { // парсит csv
        try (Scanner reader = new Scanner(Paths.get(filePath))) {
            boolean readingFirstRowFlag = false;
            String key = null;
            while (reader.hasNextLine()) {
                String row = reader.nextLine();
                if (!readingFirstRowFlag) {
                    readingFirstRowFlag = true;
                    continue;
                }
                if (row.isEmpty()) continue;
                String[] arr = row.split(";");
                String city = arr[0].trim().replace("\"", "");
                String street = arr[1].trim().replace("\"", "");
                String house = arr[2].trim().replace("\"", "");
                String floor = arr[3].trim().replace("\"", "");
                key = city + ";" + street + ";" + house + ";" + floor;
                duplicates.addPlace(key);
                floors.addInformationOfFloors(city, Integer.parseInt(floor));
            }
            reader.close();
            outDuplicates(duplicates);
            System.out.println();
            outFloors(floors);
            return true;
        } catch (IOException e) {
            System.out.println("Файл не найден или недоступен: " + filePath);
        }
        return false;
    }

    public static boolean parsingXmlFileAndOutput(String filePath, Duplicates duplicates, Floors floors) {
        try {
            XMLInputFactory factory = XMLInputFactory.newInstance(); //фабрика для создания xml парсеров
            XMLEventReader eventReader = factory.createXMLEventReader(new FileInputStream(filePath));
            while (eventReader.hasNext()) {
                XMLEvent event = eventReader.nextEvent();
                if (event.isStartElement()) {
                    StartElement startElement = event.asStartElement();
                    if ("item".equals(startElement.getName().getLocalPart())) {
                        String city = getAttribute(startElement, "city");
                        String street = getAttribute(startElement, "street");
                        String house = getAttribute(startElement, "house");
                        String floor = getAttribute(startElement, "floor");
                        String key = city + ";" + street + ";" + house + ";" + floor;
                        duplicates.addPlace(key);
                        floors.addInformationOfFloors(city, Integer.parseInt(floor));
                    }
                }
            }
            eventReader.close();
            outDuplicates(duplicates);
            System.out.println();
            outFloors(floors);
            return true;
        } catch (java.io.FileNotFoundException e) {
            System.out.println("File is not present in the specified path: " + e.getMessage());
        } catch (javax.xml.stream.XMLStreamException e) {
            System.out.println("An error occurred during parsing: " + e.getMessage());
        }
        return false;
    }

    private static String getAttribute(StartElement startElement, String name) {
        Attribute attr = startElement.getAttributeByName(new javax.xml.namespace.QName(name));
        return attr != null ? attr.getValue() : "";
    }

    public static void outDuplicates(Duplicates duplicates) {
        for (String key : duplicates.getDuplicatesMap().keySet()) {
            if (duplicates.getDuplicatesMap().get(key) > 1) {
                System.out.println(key + " => Счетчик: " + duplicates.getDuplicatesMap().get(key));
            }
        }
    }

    public static void outFloors(Floors floors) {
        for (String key : floors.getFloorMap().keySet()) {
            System.out.println("Город: " + key);
            System.out.println("1 этажный: " + floors.getFloorMap().get(key)[0]);
            System.out.println("2 этажные: " + floors.getFloorMap().get(key)[1]);
            System.out.println("3 этажные: " + floors.getFloorMap().get(key)[2]);
            System.out.println("4 этажные: " + floors.getFloorMap().get(key)[3]);
            System.out.println("5 этажные: " + floors.getFloorMap().get(key)[4]);
            System.out.println();
        }
    }
}