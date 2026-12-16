'use strict';
/**
 * Linked-list helpers (the Java files declare these per file as nested classes).
 *   Node            - { val, next, prev } (prev is only used by doubly linked lists)
 *   build(...vals)  - singly linked list, returns the head (null for no values)
 *   buildDll(...v)  - doubly linked list
 *   buildWithCycle(pos, ...vals) - tail links back to the node at index pos (-1: no cycle)
 *   str(head)       - "1 -> 2 -> 3" or "(empty)"
 *   dllStr(head)    - "1 <-> 2 <-> 3   (backward: 3,2,1)" (checks prev links too)
 */
class Node {
    constructor(val, next = null) {
        this.val = val;
        this.next = next;
        this.prev = null;
    }
}

function build(...vals) {
    const dummy = new Node(0);
    let t = dummy;
    for (const v of vals) t = t.next = new Node(v);
    return dummy.next;
}

function buildDll(...vals) {
    let head = null, tail = null;
    for (const v of vals) {
        const n = new Node(v);
        if (head === null) head = n;
        else { tail.next = n; n.prev = tail; }
        tail = n;
    }
    return head;
}

function buildWithCycle(pos, ...vals) {
    const dummy = new Node(0);
    let t = dummy, entry = null;
    vals.forEach((v, i) => {
        t = t.next = new Node(v);
        if (i === pos) entry = t;
    });
    if (pos >= 0) t.next = entry;                     // create the loop
    return dummy.next;
}

function str(h) {
    const parts = [];
    for (let t = h; t !== null; t = t.next) parts.push(t.val);
    return parts.length ? parts.join(' -> ') : '(empty)';
}

function dllStr(h) {
    if (h === null) return '(empty)';
    const fwd = [];
    let last = null;
    for (let t = h; t !== null; last = t, t = t.next) fwd.push(t.val);
    const back = [];
    for (let b = last; b !== null; b = b.prev) back.push(b.val);
    return fwd.join(' <-> ') + '   (backward: ' + back.join(',') + ')';
}

function toArray(h) {
    const a = [];
    for (let t = h; t !== null; t = t.next) a.push(t.val);
    return a;
}

module.exports = { Node, build, buildDll, buildWithCycle, str, dllStr, toArray };
