'use strict';
/**
 * Shared helpers for the JS solutions.
 *
 * show(x) formats a value the way Java's toString / Arrays.toString does, so the JS
 * programs print the same lines as their Java twins:
 *   [1, 2, 3]   nested arrays [[1, 2], [3]]   Map -> {k=v, ...}   null -> "null"
 * out(...parts) prints parts separated by single spaces (strings as-is, others via show).
 */
function show(x) {
    if (x === null || x === undefined) return 'null';
    if (Array.isArray(x) || ArrayBuffer.isView(x)) return '[' + Array.from(x, show).join(', ') + ']';
    if (x instanceof Map) return '{' + [...x].map(([k, v]) => show(k) + '=' + show(v)).join(', ') + '}';
    if (x instanceof Set) return '[' + [...x].map(show).join(', ') + ']';
    if (typeof x === 'object' && x.toString !== Object.prototype.toString) return x.toString();
    if (typeof x === 'object') return '{' + Object.entries(x).map(([k, v]) => k + '=' + show(v)).join(', ') + '}';
    return String(x);
}

function out(...parts) {
    console.log(parts.map(p => (typeof p === 'string' ? p : show(p))).join(' '));
}

module.exports = { show, out };
