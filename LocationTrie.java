import java.util.*;

public class LocationTrie {
    private static class Node {
        Map<Character, Node> children = new HashMap<>();
        String word; // null illa na, inga oru word mudiyudhu
    }

    private Node root = new Node();

    public void insert(String word) {
        Node cur = root;
        for (char c : word.toLowerCase().toCharArray()) {
            cur = cur.children.computeIfAbsent(c, k -> new Node());
        }
        cur.word = word;
    }

    public List<String> autocomplete(String prefix) {
        Node cur = root;
        for (char c : prefix.toLowerCase().toCharArray()) {
            cur = cur.children.get(c);
            if (cur == null) return new ArrayList<>();
        }
        List<String> result = new ArrayList<>();
        collect(cur, result);
        return result;
    }

    private void collect(Node node, List<String> result) {
        if (node.word != null) result.add(node.word);
        for (Node child : node.children.values()) {
            collect(child, result);
        }
    }
}
