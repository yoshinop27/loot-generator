package edu.grinnell.csc207.lootgenerator;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.io.BufferedReader;
import java.io.IOException;
import java.util.List;
import java.util.Random;
import java.util.Scanner;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;


public class LootGenerator {
    /** The path to the dataset (either the small or large set). */
    private static final String DATA_SET = "data/small";

    /** Shared RNG so helper methods don't reseed on every call. */
    private static final Random RNG = new Random();

    /**
     * @return true or false randomly
     */
    public static boolean halfChance() {
        return RNG.nextBoolean();
    }

    /**
     * Picks a random monster entry from the provided hash map.
     *
     * @param monstatsHash hash map of monster name and remaining values
     * @return the reconstructed tab-delimited monstats row
     */
    public static String randomMonster(HashMap<String, String[]> monstatsHash) {
        if (monstatsHash == null || monstatsHash.isEmpty()) {
            throw new IllegalArgumentException("monstats hash map cannot be null/empty");
        }
        List<String> names = new ArrayList<>(monstatsHash.keySet());
        String monsterName = names.get(RNG.nextInt(names.size()));
        return monsterName;
    }

    /**
     * Repeatedly grab item from treausure class until the item selected is a base item
     * @param treasureClass the treasure class we start with and search for in our hashmap
     * @param hashmap data structure containing treasure classes and dropped items
     * @return a base item dropped by our treasure class/ children of our tc
     */
    public static String getBaseItem(String treasureClass, HashMap<String, String[]> hashmap) {
        // Select random position
        while (true) {
            String[] item_line = hashmap.get(treasureClass);
            // Get our random item
            Random RNG = new Random();
            int index = RNG.nextInt(item_line.length);
            // Check if base item
            String item = item_line[index];
            if (!hashmap.containsKey(item)){
                return item;
            }
            treasureClass = item;
        }
    }

    /**
     * Insert all lines of our file into a hashmap
     * @return the hash map
     */
    public static HashMap<String, String[]> insertToHashMap(String file){
        Path tcPath = Paths.get(DATA_SET, file);
        try (BufferedReader reader = Files.newBufferedReader(tcPath)) {
            // Find target line
            String line;
            HashMap<String, String[]> hashmap = new HashMap<>();
            // Add each line into our hashmap
            while ((line = reader.readLine()) != null) {
                String[] total_line = line.split("\t");
                String[] value = Arrays.copyOfRange(total_line, 1, 4);
                hashmap.put(total_line[0], value);
            }
            return hashmap;
        } catch (IOException e) {
            System.err.println(e.getMessage());
            return null;
        }
    }

    /**
     * Insert all lines of our suffixes/affixes into a list
     * @return the list
     */
    public static List<String[]> insertToList(String file){
        Path tcPath = Paths.get(DATA_SET, file);
        try (BufferedReader reader = Files.newBufferedReader(tcPath)) {
            // Find target line
            String line;
            List<String[]> lines = new ArrayList<>();
            // Add each line into our list
            while ((line = reader.readLine()) != null) {
                String[] total_line = line.split("\t");
                lines.add(total_line);
            }
            return lines;
        } catch (IOException e) {
            System.err.println(e.getMessage());
            return null;
        }
    }

    /**
     * Takes a piece of armor and returns defense value
     * @param hashmap a hashmap of our armor and value range
     * @param armor the piece of armor we have
     * @return our defense value for our selected piece
     */
    public static int generateDefenseItem(HashMap<String, String[]> hashmap, String armor){
        // Get range
        String[] range = hashmap.get(armor);
        // Select Random range
        Random RNG = new Random();
        int low = Integer.parseInt(range[0]);
        int high = Integer.parseInt(range[1]);
        if (high <= low){
            return low;
        }
        return RNG.nextInt(low, high);
    }

    /**
     * 
     * @param list a list of prefixes and suffixes lines
     * @return random prefix or suffix line
     */
    public static String[] prefix_suffix(List<String[]> list) {
        int index = RNG.nextInt(list.size());
        return list.get(index);
    } 
    
    public static void main(String[] args) throws IOException {
        System.out.println("This program kills monsters and generates loot!");
        // Create hash maps/lists
        HashMap<String, String[]> monsters = insertToHashMap("monstats.txt");
        HashMap<String, String[]> treasures = insertToHashMap("TreasureClassEx.txt");
        HashMap<String, String[]> defenses = insertToHashMap("armor.txt");
        List<String[]> prefixes = insertToList("MagicPrefix.txt");
        List<String[]> suffixes = insertToList("MagicSuffix.txt");
        Scanner scanner = new Scanner(System.in);
        Boolean play = true;
        while (play) {
            // Set variables
            String monster = randomMonster(monsters);
            String treasure = monsters.get(monster)[2];
            String item = getBaseItem(treasure, treasures);
            int defense = generateDefenseItem(defenses, item);
            String[] prefix = {""};
            String[] suffix = {""};
            Boolean suf;
            Boolean pre;
            // Set suffix/prefix
            if (pre = halfChance()){
                prefix = prefix_suffix(prefixes);
            } 
            if (suf = halfChance()){
                suffix = prefix_suffix(suffixes);
            }
            // All prints
            System.out.printf("\nFight %s\n", monster);
            System.out.printf("You have slain %s!\n", monster);
            System.out.printf("%s dropped:\n", monster);
            System.out.printf("%s %s %s\n", prefix[0], item, suffix[0]);
            System.out.printf("Defense: %d\n", defense);
            if (pre){
                int low = Integer.parseInt(prefix[2]);
                int high = Integer.parseInt(prefix[3]);
                int value;
                if (high <= low) {
                    value = low;
                } else {
                    value = RNG.nextInt(low, high);
                }
                System.out.printf("%d %s\n", value, prefix[1]);
            }
            if (suf){
                int low = Integer.parseInt(suffix[2]);
                int high = Integer.parseInt(suffix[3]);
                int value;
                if (high <= low) {
                    value = low;
                } else {
                    value = RNG.nextInt(low, high);
                }
                System.out.printf("%d %s\n", value, suffix[1]);
            }
            System.out.println("\n Would you like to play again? [Yes or No]: ");
            if (scanner.next().toLowerCase().equals("no")){
                play = false;
            }
        }
    }
}
