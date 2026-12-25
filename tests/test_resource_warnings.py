"""Regression test: tools/build_knowledge.py must not leak file handles.

v61 sections 1-7 task 9 (ResourceWarnings): every open() in the builder
must be a context manager (``with open(...)``), so no ResourceWarning is
emitted for unclosed files. Static AST check — importing the builder
would run build setup, so this scans the source instead.
"""
import ast
import os
import unittest

HERE = os.path.dirname(os.path.abspath(__file__))
BUILDER = os.path.join(HERE, '..', 'tools', 'build_knowledge.py')


class TestNoUnclosedFiles(unittest.TestCase):
    def test_every_open_is_a_context_manager(self):
        with open(BUILDER, encoding='utf-8') as f:
            tree = ast.parse(f.read(), filename=BUILDER)
        managed = set()
        for node in ast.walk(tree):
            if isinstance(node, ast.With):
                for item in node.items:
                    managed.add(id(item.context_expr))
        bare = [node.lineno for node in ast.walk(tree)
                if isinstance(node, ast.Call)
                and isinstance(node.func, ast.Name)
                and node.func.id == 'open'
                and id(node) not in managed]
        self.assertEqual(bare, [],
                         f'unclosed open() at lines {bare} in build_knowledge.py')


if __name__ == '__main__':
    unittest.main()
