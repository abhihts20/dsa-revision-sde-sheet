'use strict';
/**
 * Data structures JavaScript doesn't ship with, used across the solutions.
 *
 *   Heap   - binary heap with a comparator (Java's PriorityQueue). Min-heap by default;
 *            pass (a, b) => b - a for a max-heap. push/pop O(log n), peek O(1).
 *   Deque  - ring-buffer double-ended queue (Java's ArrayDeque). Every end operation O(1).
 *            (Array.prototype.shift is O(n), so BFS queues use Deque or a head index.)
 *   mulMod / powMod - modular arithmetic through BigInt. A product of two numbers below
 *            1e9+7 can reach ~1e18, beyond Number's exact range (2^53 ~ 9e15), where Java
 *            uses 64-bit long.
 */
class Heap {
    constructor(cmp = (a, b) => a - b) {
        this.a = [];
        this.cmp = cmp;
    }

    get size() { return this.a.length; }

    isEmpty() { return this.a.length === 0; }

    peek() { return this.a[0]; }

    push(x) {
        const a = this.a;
        a.push(x);
        let i = a.length - 1;
        while (i > 0) {                               // sift up while smaller than the parent
            const p = (i - 1) >> 1;
            if (this.cmp(a[i], a[p]) >= 0) break;
            [a[i], a[p]] = [a[p], a[i]];
            i = p;
        }
        return this;
    }

    pop() {
        const a = this.a;
        if (a.length === 0) return undefined;
        const top = a[0], last = a.pop();
        if (a.length > 0) {
            a[0] = last;
            let i = 0;
            for (;;) {                                // sift down towards the smaller child
                const l = 2 * i + 1, r = l + 1;
                let m = i;
                if (l < a.length && this.cmp(a[l], a[m]) < 0) m = l;
                if (r < a.length && this.cmp(a[r], a[m]) < 0) m = r;
                if (m === i) break;
                [a[i], a[m]] = [a[m], a[i]];
                i = m;
            }
        }
        return top;
    }

    toArray() { return this.a.slice(); }
}

class Deque {
    constructor() {
        this.buf = new Array(16);
        this.head = 0;
        this.len = 0;
    }

    get size() { return this.len; }

    isEmpty() { return this.len === 0; }

    grow() {
        const nb = new Array(this.buf.length * 2);
        for (let i = 0; i < this.len; i++) nb[i] = this.buf[(this.head + i) % this.buf.length];
        this.buf = nb;
        this.head = 0;
    }

    pushBack(x) {
        if (this.len === this.buf.length) this.grow();
        this.buf[(this.head + this.len++) % this.buf.length] = x;
    }

    pushFront(x) {
        if (this.len === this.buf.length) this.grow();
        this.head = (this.head - 1 + this.buf.length) % this.buf.length;
        this.buf[this.head] = x;
        this.len++;
    }

    popFront() {
        if (this.len === 0) return undefined;
        const x = this.buf[this.head];
        this.buf[this.head] = undefined;
        this.head = (this.head + 1) % this.buf.length;
        this.len--;
        return x;
    }

    popBack() {
        if (this.len === 0) return undefined;
        const i = (this.head + this.len - 1) % this.buf.length;
        const x = this.buf[i];
        this.buf[i] = undefined;
        this.len--;
        return x;
    }

    peekFront() { return this.len ? this.buf[this.head] : undefined; }

    peekBack() { return this.len ? this.buf[(this.head + this.len - 1) % this.buf.length] : undefined; }

    toArray() {
        const r = [];
        for (let i = 0; i < this.len; i++) r.push(this.buf[(this.head + i) % this.buf.length]);
        return r;
    }
}

function mulMod(a, b, m) {
    return Number((BigInt(a) * BigInt(b)) % BigInt(m));
}

function powMod(base, exp, m) {
    let r = 1n, b = ((BigInt(base) % BigInt(m)) + BigInt(m)) % BigInt(m), e = BigInt(exp);
    const M = BigInt(m);
    while (e > 0n) {
        if (e & 1n) r = (r * b) % M;
        b = (b * b) % M;
        e >>= 1n;
    }
    return Number(r % M);
}

module.exports = { Heap, Deque, mulMod, powMod };
