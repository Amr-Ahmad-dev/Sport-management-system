package sports.trie;

/**
 * A single node in a trie layer.
 *
 * Each layer is a LINKED LIST of TrieNodes sharing the same depth.
 *  - value        : the character this node represents ('A'-'Z' or '0'-'9')
 *  - nextSibling  : next node in the SAME linked list (same depth/layer)
 *  - firstChild   : head of the linked list one level deeper
 *  - dataPointer  : non-null only at a terminal node; holds Member/Club/Sport
 */
public class TrieNode {

    public char value;
    public TrieNode nextSibling;   // horizontal — same layer
    public TrieNode firstChild;    // vertical   — next layer
    public Object dataPointer;     // Member | Club | Sport (null if not terminal)

    public TrieNode(char value) {
        this.value = value;
        this.nextSibling = null;
        this.firstChild  = null;
        this.dataPointer = null;
    }
}
