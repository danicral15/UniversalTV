"""Verify SHA-1 piece hashes against local bytes; no tracker, network or download."""
import hashlib
import unittest

def verify_pieces(data: bytes, piece_length: int, expected: bytes) -> bool:
    if not 1 <= piece_length <= 16 * 1024 * 1024 or len(expected) % 20:
        raise ValueError('invalid piece metadata')
    count = (len(data) + piece_length - 1) // piece_length
    if len(expected) != count * 20:
        return False
    return all(hashlib.sha1(data[i*piece_length:(i+1)*piece_length]).digest() == expected[i*20:(i+1)*20] for i in range(count))

class IntegrityTest(unittest.TestCase):
    def test_valid(self):
        self.assertTrue(verify_pieces(b'abcdef',4,hashlib.sha1(b'abcd').digest()+hashlib.sha1(b'ef').digest()))
    def test_corrupt(self):
        self.assertFalse(verify_pieces(b'abcdeg',4,hashlib.sha1(b'abcd').digest()+hashlib.sha1(b'ef').digest()))
    def test_count(self):
        self.assertFalse(verify_pieces(b'abc',4,b''))
    def test_bounds(self):
        with self.assertRaises(ValueError): verify_pieces(b'a',0,b'')
if __name__ == '__main__': unittest.main()
