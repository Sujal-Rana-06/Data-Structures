package braille;

import java.util.ArrayList;

/**
 * Contains methods to translate Braille to English and English to Braille using
 * a BST.
 * Reads encodings, adds characters, and traverses tree to find encodings.
 * 
 * @author Seth Kelley
 * @author Kal Pandit
 */
public class BrailleTranslator {

    private TreeNode treeRoot;

    /**
     * Default constructor, sets symbols to an empty ArrayList
     */
    public BrailleTranslator() {
        treeRoot = null;
    }

    /**
     * Reads encodings from an input file as follows:
     * - One line has the number of characters
     * - n lines with character (as char) and encoding (as string) space-separated
     * USE StdIn.readChar() to read character and StdIn.readLine() after reading
     * encoding
     * 
     * @param inputFile the input file name
     */
    public void createSymbolTree(String inputFile) {

        /* PROVIDED, DO NOT EDIT */

        StdIn.setFile(inputFile);
        int numberOfChars = Integer.parseInt(StdIn.readLine());
        for (int i = 0; i < numberOfChars; i++) {
            Symbol s = readSingleEncoding();
            addCharacter(s);
        }
    }

    /**
     * Reads one line from an input file and returns its corresponding
     * Symbol object
     * 
     * ONE line has a character and its encoding (space separated)
     * 
     * @return the symbol object
     */
    public Symbol readSingleEncoding() {
        // WRITE YOUR CODE HERE        
        char character = StdIn.readChar();
        String encoding = StdIn.readString();
        StdIn.readLine();

        return new Symbol(character, encoding); // Replace this line, it is provided so your code compiles
    }

    /**
     * Adds a character into the BST rooted at treeRoot.
     * Traces encoding path (0 = left, 1 = right), starting with an empty root.
     * Last digit of encoding indicates position (left or right) of character within
     * parent.
     * 
     * @param newSymbol the new symbol object to add
     */
    public void addCharacter(Symbol newSymbol) {
        // WRITE YOUR CODE HERE
        if (treeRoot == null) {
            treeRoot = new TreeNode(new Symbol(Character.MIN_VALUE, ""), null, null);
        }

        String encoding = newSymbol.getEncoding();
        TreeNode current = treeRoot;
        String partialEncoding = "";

        for (int i = 0; i < encoding.length(); i++) {
            char character = encoding.charAt(i);
            partialEncoding += character;
            TreeNode nextNode;

            if (character == 'L') {
                if (current.getLeft() == null){
                    current.setLeft(new TreeNode(new Symbol(Character.MIN_VALUE, partialEncoding), null, null));
                }
                nextNode = current.getLeft();
            } else {
                if (current.getRight() == null) {
                    current.setRight(new TreeNode(new Symbol(Character.MIN_VALUE, partialEncoding), null, null));
                }
                nextNode = current.getRight();
            }
            current = nextNode;
        }
        current.setSymbol(newSymbol);
    }


    /**
     * Given a sequence of characters, traverse the tree based on the characters
     * to find the TreeNode it leads to
     * 
     * @param encoding Sequence of braille (Ls and Rs)
     * @return Returns the TreeNode of where the characters lead to, or null if there is no path
     */
    public TreeNode getSymbolNode(String encoding) {
        // WRITE YOUR CODE HERE
        TreeNode current = treeRoot;

        for (int i = 0; i < encoding.length(); i++) {
            char character = encoding.charAt(i);
            
            if (character == 'L') {
                current = current.getLeft();
            } else if (character == 'R') {
                current = current.getRight();
            }
            if (current == null) {
                return null;
            }
        }

        return current; // Replace this line, it is provided so your code compiles
    }

    private boolean isCharacterMatch(TreeNode node, char character) {
        return node != null && node.getSymbol() != null && node.getSymbol().hasCharacter() && node.getSymbol().getCharacter() == character;
    }

    private String search(TreeNode node, char character) {
        if (node == null) return null;

        if (isCharacterMatch(node, character)) {
            return node.getSymbol().getEncoding();
        }

        String leftResult = search(node.getLeft(), character);
        if (leftResult != null) {
            return leftResult;
        }

        return search(node.getRight(), character);
    }

    /**
     * Given a character to look for in the tree will return the encoding of the
     * character
     * 
     * @param character The character that is to be looked for in the tree
     * @return Returns the String encoding of the character
     */
    public String findBrailleEncoding(char character) {
        // WRITE YOUR CODE HERE
        return search(treeRoot, character); // Replace this line, it is provided so your code compiles
    }

    /**
     * Given a prefix to a Braille encoding, return an ArrayList of all encodings that start with
     * that prefix
     * 
     * @param start the prefix to search for
     * @return all Symbol nodes which have encodings starting with the given prefix
     */
    public ArrayList<Symbol> encodingsStartWith(String start) {
        // WRITE YOUR CODE HERE
        ArrayList<Symbol> results = new ArrayList<>();
        TreeNode startNode = getSymbolNode(start);
        if (startNode == null) {
            return null;
        }

        ArrayList<TreeNode> stack = new ArrayList<>();
        stack.add(startNode);

        while(!stack.isEmpty()) {
            TreeNode node = stack.remove(stack.size() - 1);
            if (node.getSymbol() != null && node.getSymbol().hasCharacter()) {
                results.add(node.getSymbol());
            }
            if (node.getRight() != null) {
                stack.add(node.getRight());
            }
            if (node.getLeft() != null) {
                stack.add(node.getLeft());
            }
        }
        return results; // Replace this line, it is provided so your code compiles
    }

    /**
     * Reads an input file and processes encodings six chars at a time.
     * Then, calls getSymbolNode on each six char chunk to get the
     * character.
     * 
     * Return the result of all translations, as a String.
     * @param input the input file
     * @return the translated output of the Braille input
     */
    public String translateBraille(String input) {
        // WRITE YOUR CODE HERE
        StdIn.setFile(input);
        String encoding = StdIn.readLine();
        StringBuilder result = new StringBuilder();

        for (int i = 0; i < encoding.length(); i += 6) {
            int end = Math.min(i + 6, encoding.length());
            String portion = encoding.substring(i, end);
            TreeNode node = getSymbolNode(portion);

            if (node != null && node.getSymbol() != null && node.getSymbol().hasCharacter()) {
                result.append(node.getSymbol().getCharacter());
            }
        }

        return result.toString(); // Replace this line, it is provided so your code compiles
    }

    /**
     * Given a character, delete it from the tree and delete any encodings not
     * attached to a character (ie. no children).
     * 
     * @param symbol the symbol to delete
     */
    public void deleteSymbol(char symbol) {
        // WRITE YOUR CODE HERE
        String encoding = findBrailleEncoding(symbol);
        if (encoding == null) return;

        TreeNode parent = null;
        TreeNode current = treeRoot;

        // Traverse to the target node
        for (int i = 0; i < encoding.length(); i++) {
            char c = encoding.charAt(i);
            parent = current;
            current = (c == 'L') ? current.getLeft() : current.getRight();
        }

        // Unhook the target node
        if (parent != null) {
            if (parent.getLeft() == current) {
                parent.setLeft(null);
            } else {
                parent.setRight(null);
            }
        } else {
            treeRoot = null; // If the root itself is the target
        }

        // Remove empty intermediate nodes
        for (int i = encoding.length() - 1; i > 0; i--) {
            String partialEncoding = encoding.substring(0, i);
            TreeNode node = getSymbolNode(partialEncoding);
            if (node != null && node.getLeft() == null && node.getRight() == null && !node.getSymbol().hasCharacter()) {
                TreeNode parentNode = getSymbolNode(partialEncoding.substring(0, partialEncoding.length() - 1));
                if (parentNode != null) {
                    if (partialEncoding.charAt(partialEncoding.length() - 1) == 'L') {
                        parentNode.setLeft(null);
                    } else {
                        parentNode.setRight(null);
                    }
                }
            }
        }
        if (treeRoot != null && treeRoot.getLeft() == null && treeRoot.getRight() == null && !treeRoot.getSymbol().hasCharacter()) {
            treeRoot = null;
        }
    }

    public TreeNode getTreeRoot() {
        return this.treeRoot;
    }

    public void setTreeRoot(TreeNode treeRoot) {
        this.treeRoot = treeRoot;
    }

    public void printTree() {
        printTree(treeRoot, "", false, true);
    }

    private void printTree(TreeNode n, String indent, boolean isRight, boolean isRoot) {
        StdOut.print(indent);

        // Print out either a right connection or a left connection
        if (!isRoot)
            StdOut.print(isRight ? "|+R- " : "--L- ");

        // If we're at the root, we don't want a 1 or 0
        else
            StdOut.print("+--- ");

        if (n == null) {
            StdOut.println("null");
            return;
        }
        // If we have an associated character print it too
        if (n.getSymbol() != null && n.getSymbol().hasCharacter()) {
            StdOut.print(n.getSymbol().getCharacter() + " -> ");
            StdOut.print(n.getSymbol().getEncoding());
        }
        else if (n.getSymbol() != null) {
            StdOut.print(n.getSymbol().getEncoding() + " ");
            if (n.getSymbol().getEncoding().equals("")) {
                StdOut.print("\"\" ");
            }
        }
        StdOut.println();

        // If no more children we're done
        if (n.getSymbol() != null && n.getLeft() == null && n.getRight() == null)
            return;

        // Add to the indent based on whether we're branching left or right
        indent += isRight ? "|    " : "     ";

        printTree(n.getRight(), indent, true, false);
        printTree(n.getLeft(), indent, false, false);
    }

}