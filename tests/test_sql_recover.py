import sys
from pathlib import Path
sys.path.insert(0, str(Path(__file__).resolve().parents[1] / "tools"))
import sql_recover

def test_recovery_returns_stray_ledger_shape():
    drugs, order, stray, stats = sql_recover.recover("-- empty fixture")
    assert isinstance(drugs, dict)
    assert isinstance(order, list)
    assert isinstance(stray, list)
    assert hasattr(stats, "items")
