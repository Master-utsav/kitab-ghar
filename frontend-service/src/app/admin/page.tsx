"use client";

import Link from "next/link";
import { useCallback, useEffect, useState } from "react";
import {
  BookOpen,
  Loader2,
  Mail,
  Pencil,
  Plus,
  ReceiptText,
  RefreshCw,
  ShieldAlert,
  Sparkles,
  Trash2,
  Users,
} from "lucide-react";
import { toast } from "sonner";
import { bookApi, mailApi, otpApi, paymentApi, userApi } from "@/lib/api";
import { useAuth } from "@/context/AuthContext";
import type {
  BookDto,
  BookPayload,
  PaymentDto,
  PaymentStatus,
  UserDto,
  UserRole,
} from "@/types/api";
import { Badge } from "@/components/ui/badge";
import { Button } from "@/components/ui/button";
import {
  Card,
  CardContent,
  CardDescription,
  CardHeader,
  CardTitle,
} from "@/components/ui/card";
import {
  Dialog,
  DialogContent,
  DialogDescription,
  DialogFooter,
  DialogHeader,
  DialogTitle,
} from "@/components/ui/dialog";
import { Input } from "@/components/ui/input";
import { Label } from "@/components/ui/label";
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from "@/components/ui/select";
import { Tabs, TabsContent, TabsList, TabsTrigger } from "@/components/ui/tabs";
import { Textarea } from "@/components/ui/textarea";
import { extractErrorMessage, formatCurrency, formatDate } from "@/lib/utils";

const EMPTY_BOOK: BookPayload = {
  title: "",
  author: "",
  isbn: "",
  category: "",
  description: "",
  price: 299,
  stockQuantity: 10,
  coverImageUrl: "",
};

const PAYMENT_STATUSES: PaymentStatus[] = [
  "PENDING",
  "COMPLETED",
  "FAILED",
  "REFUNDED",
];

export default function AdminPage() {
  const { loading: authLoading, isAuthenticated, isAdmin } = useAuth();

  const [books, setBooks] = useState<BookDto[]>([]);
  const [users, setUsers] = useState<UserDto[]>([]);
  const [payments, setPayments] = useState<PaymentDto[]>([]);
  const [loadingData, setLoadingData] = useState(false);

  // Book Modal
  const [bookModalOpen, setBookModalOpen] = useState(false);
  const [editingBookId, setEditingBookId] = useState<number | null>(null);
  const [bookForm, setBookForm] = useState<BookPayload>(EMPTY_BOOK);
  const [savingBook, setSavingBook] = useState(false);

  // Mail Console
  const [mailKind, setMailKind] = useState<"otp" | "welcome" | "new-book">("welcome");
  const [mailTo, setMailTo] = useState("");
  const [mailUserName, setMailUserName] = useState("");
  const [mailOtp, setMailOtp] = useState("123456");
  const [mailBookTitle, setMailBookTitle] = useState("");
  const [mailAuthor, setMailAuthor] = useState("");
  const [mailIsbn, setMailIsbn] = useState("");
  const [mailPrice, setMailPrice] = useState("499");
  const [sendingMail, setSendingMail] = useState(false);

  const loadAll = useCallback(async () => {
    setLoadingData(true);
    try {
      const [bRes, uRes, pRes] = await Promise.allSettled([
        bookApi.list(),
        userApi.adminAll(),
        paymentApi.adminAll(),
      ]);
      if (bRes.status === "fulfilled") setBooks(bRes.value.data.object || []);
      if (uRes.status === "fulfilled") setUsers(uRes.value.data.object || []);
      if (pRes.status === "fulfilled") setPayments(pRes.value.data.object || []);
    } finally {
      setLoadingData(false);
    }
  }, []);

  useEffect(() => {
    if (!authLoading && isAdmin) {
      loadAll();
    }
  }, [authLoading, isAdmin, loadAll]);

  if (authLoading) {
    return (
      <div className="mx-auto max-w-6xl px-4 py-16 text-sm text-muted-foreground">
        Checking credentials...
      </div>
    );
  }

  if (!isAuthenticated || !isAdmin) {
    return (
      <div className="mx-auto max-w-lg px-4 py-20 text-center">
        <Card>
          <CardContent className="py-12">
            <ShieldAlert className="mx-auto h-10 w-10 text-primary" />
            <h1 className="mt-4 font-serif text-2xl font-bold">
              Admin Desk Restricted
            </h1>
            <p className="mt-2 text-sm text-muted-foreground">
              This desk requires an account with the <span className="font-mono font-semibold">ADMIN</span> role.
            </p>
            <div className="mt-6 flex justify-center gap-3">
              <Button asChild>
                <Link href="/login">Sign in</Link>
              </Button>
              <Button variant="outline" asChild>
                <Link href="/books">Back to Catalog</Link>
              </Button>
            </div>
          </CardContent>
        </Card>
      </div>
    );
  }

  const openCreateBook = () => {
    setEditingBookId(null);
    setBookForm(EMPTY_BOOK);
    setBookModalOpen(true);
  };

  const openEditBook = (book: BookDto) => {
    setEditingBookId(book.bookId);
    setBookForm({
      title: book.title,
      author: book.author,
      isbn: book.isbn,
      category: book.category || "",
      description: book.description || "",
      price: book.price,
      stockQuantity: book.stockQuantity,
      coverImageUrl: book.coverImageUrl || "",
    });
    setBookModalOpen(true);
  };

  const handleSaveBook = async (e: React.FormEvent) => {
    e.preventDefault();
    setSavingBook(true);
    try {
      const payload: BookPayload = {
        ...bookForm,
        price: Number(bookForm.price),
        stockQuantity: Number(bookForm.stockQuantity),
      };
      if (editingBookId) {
        await bookApi.update(editingBookId, payload);
        toast.success("Book updated");
      } else {
        await bookApi.create(payload);
        toast.success("Book added (admin notification triggered)");
      }
      setBookModalOpen(false);
      await loadAll();
    } catch (err) {
      toast.error(extractErrorMessage(err, "Failed to save book"));
    } finally {
      setSavingBook(false);
    }
  };

  const handleDeleteBook = async (bookId: number) => {
    if (!window.confirm("Remove this book from the catalog?")) return;
    try {
      await bookApi.delete(bookId);
      toast.success("Book deleted");
      setBooks((prev) => prev.filter((b) => b.bookId !== bookId));
    } catch (err) {
      toast.error(extractErrorMessage(err, "Delete failed"));
    }
  };

  const handleRoleChange = async (userId: number, role: UserRole) => {
    try {
      await userApi.adminUpdateRole(userId, role);
      toast.success(`Updated user #${userId} role to ${role}`);
      setUsers((prev) =>
        prev.map((u) => (u.userId === userId ? { ...u, role } : u))
      );
    } catch (err) {
      toast.error(extractErrorMessage(err, "Role update failed"));
    }
  };

  const handleCleanupOtps = async () => {
    try {
      await otpApi.adminCleanupExpired();
      toast.success("Expired OTPs cleaned up");
    } catch (err) {
      toast.error(extractErrorMessage(err, "OTP cleanup failed"));
    }
  };

  const handlePaymentStatus = async (paymentId: number, status: PaymentStatus) => {
    try {
      await paymentApi.adminUpdateStatus(paymentId, status);
      toast.success(`Payment #${paymentId} marked ${status}`);
      setPayments((prev) =>
        prev.map((p) => (p.paymentId === paymentId ? { ...p, status } : p))
      );
    } catch (err) {
      toast.error(extractErrorMessage(err, "Status update failed"));
    }
  };

  const handleSendMail = async (e: React.FormEvent) => {
    e.preventDefault();
    setSendingMail(true);
    try {
      if (mailKind === "otp") {
        await mailApi.sendOtp({
          to: mailTo,
          otp: mailOtp,
          userName: mailUserName || undefined,
        });
      } else if (mailKind === "welcome") {
        await mailApi.sendWelcome({
          to: mailTo,
          userName: mailUserName || "Reader",
        });
      } else {
        await mailApi.sendNewBookNotification({
          to: mailTo,
          bookTitle: mailBookTitle,
          author: mailAuthor,
          isbn: mailIsbn || undefined,
          price: mailPrice ? Number(mailPrice) : undefined,
        });
      }
      toast.success("Email dispatched via mail-service!");
    } catch (err) {
      toast.error(extractErrorMessage(err, "Failed to send email"));
    } finally {
      setSendingMail(false);
    }
  };

  return (
    <div className="mx-auto max-w-6xl px-4 py-10 sm:px-6">
      <div className="flex flex-col gap-4 border-b border-border pb-6 sm:flex-row sm:items-end sm:justify-between">
        <div>
          <p className="text-xs font-medium uppercase tracking-[0.18em] text-primary">
            Curator&apos;s Console
          </p>
          <h1 className="mt-1 font-serif text-3xl font-bold sm:text-4xl">
            Admin Desk
          </h1>
        </div>
        <div className="flex gap-2">
          <Button variant="outline" onClick={loadAll} disabled={loadingData}>
            <RefreshCw className={`h-4 w-4 ${loadingData ? "animate-spin" : ""}`} />
            Refresh
          </Button>
          <Button onClick={openCreateBook}>
            <Plus className="h-4 w-4" />
            Add Book
          </Button>
        </div>
      </div>

      {/* Summary Stats */}
      <div className="mt-6 grid gap-4 sm:grid-cols-3">
        {[
          { label: "Catalog Titles", value: books.length, icon: BookOpen },
          { label: "Registered Readers", value: users.length, icon: Users },
          { label: "Payment Records", value: payments.length, icon: ReceiptText },
        ].map((stat) => (
          <Card key={stat.label}>
            <CardContent className="flex items-center justify-between p-5">
              <div>
                <p className="text-xs uppercase tracking-wider text-muted-foreground">
                  {stat.label}
                </p>
                <p className="mt-1 font-serif text-3xl font-bold">
                  {stat.value}
                </p>
              </div>
              <span className="flex h-11 w-11 items-center justify-center rounded-md bg-secondary text-primary">
                <stat.icon className="h-5 w-5" />
              </span>
            </CardContent>
          </Card>
        ))}
      </div>

      <Tabs defaultValue="books" className="mt-8">
        <TabsList className="w-full justify-start overflow-x-auto">
          <TabsTrigger value="books">
            <BookOpen className="h-4 w-4" />
            Books
          </TabsTrigger>
          <TabsTrigger value="users">
            <Users className="h-4 w-4" />
            Users
          </TabsTrigger>
          <TabsTrigger value="payments">
            <ReceiptText className="h-4 w-4" />
            Payments
          </TabsTrigger>
          <TabsTrigger value="mail">
            <Mail className="h-4 w-4" />
            Mail Console
          </TabsTrigger>
        </TabsList>

        {/* BOOKS TAB */}
        <TabsContent value="books">
          <div className="overflow-x-auto rounded-lg border border-border bg-card">
            <table className="w-full text-sm">
              <thead>
                <tr className="border-b border-border bg-secondary/60 text-left text-xs uppercase tracking-wider text-muted-foreground">
                  <th className="px-4 py-3 font-medium">Title</th>
                  <th className="px-4 py-3 font-medium">Author</th>
                  <th className="px-4 py-3 font-medium">ISBN</th>
                  <th className="px-4 py-3 font-medium">Price</th>
                  <th className="px-4 py-3 font-medium">Stock</th>
                  <th className="px-4 py-3 font-medium text-right">Actions</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-border/70">
                {books.length === 0 ? (
                  <tr>
                    <td
                      colSpan={6}
                      className="px-4 py-10 text-center text-muted-foreground"
                    >
                      No books yet. Click &ldquo;Add Book&rdquo; to stock the shelves.
                    </td>
                  </tr>
                ) : (
                  books.map((book) => (
                    <tr key={book.bookId} className="hover:bg-secondary/35">
                      <td className="px-4 py-3 font-serif font-medium">
                        {book.title}
                      </td>
                      <td className="px-4 py-3 text-muted-foreground">
                        {book.author}
                      </td>
                      <td className="px-4 py-3 font-mono text-xs">
                        {book.isbn}
                      </td>
                      <td className="px-4 py-3 font-medium">
                        {formatCurrency(book.price)}
                      </td>
                      <td className="px-4 py-3">
                        <Badge
                          variant={book.stockQuantity > 0 ? "sage" : "destructive"}
                        >
                          {book.stockQuantity}
                        </Badge>
                      </td>
                      <td className="px-4 py-3 text-right">
                        <div className="inline-flex gap-1">
                          <Button
                            variant="ghost"
                            size="icon"
                            onClick={() => openEditBook(book)}
                            title="Edit"
                          >
                            <Pencil className="h-4 w-4" />
                          </Button>
                          <Button
                            variant="ghost"
                            size="icon"
                            onClick={() => handleDeleteBook(book.bookId)}
                            title="Delete"
                          >
                            <Trash2 className="h-4 w-4 text-destructive" />
                          </Button>
                        </div>
                      </td>
                    </tr>
                  ))
                )}
              </tbody>
            </table>
          </div>
        </TabsContent>

        {/* USERS TAB */}
        <TabsContent value="users">
          <div className="mb-3 flex justify-end">
            <Button variant="outline" size="sm" onClick={handleCleanupOtps}>
              <Sparkles className="h-4 w-4" />
              Cleanup Expired OTPs
            </Button>
          </div>
          <div className="overflow-x-auto rounded-lg border border-border bg-card">
            <table className="w-full text-sm">
              <thead>
                <tr className="border-b border-border bg-secondary/60 text-left text-xs uppercase tracking-wider text-muted-foreground">
                  <th className="px-4 py-3 font-medium">ID</th>
                  <th className="px-4 py-3 font-medium">Reader</th>
                  <th className="px-4 py-3 font-medium">Email</th>
                  <th className="px-4 py-3 font-medium">Provider</th>
                  <th className="px-4 py-3 font-medium">Verified</th>
                  <th className="px-4 py-3 font-medium">Role</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-border/70">
                {users.map((u) => (
                  <tr key={u.userId} className="hover:bg-secondary/35">
                    <td className="px-4 py-3 font-mono text-xs">#{u.userId}</td>
                    <td className="px-4 py-3 font-medium">{u.userName}</td>
                    <td className="px-4 py-3 text-muted-foreground">{u.email}</td>
                    <td className="px-4 py-3">
                      <Badge variant="outline">{u.authProvider}</Badge>
                    </td>
                    <td className="px-4 py-3">
                      <Badge variant={u.isEmailVerified ? "sage" : "amber"}>
                        {u.isEmailVerified ? "Verified" : "Pending"}
                      </Badge>
                    </td>
                    <td className="px-4 py-3">
                      <Select
                        value={u.role}
                        onValueChange={(v) =>
                          handleRoleChange(u.userId, v as UserRole)
                        }
                      >
                        <SelectTrigger className="h-8 w-28 text-xs">
                          <SelectValue />
                        </SelectTrigger>
                        <SelectContent>
                          <SelectItem value="USER">USER</SelectItem>
                          <SelectItem value="ADMIN">ADMIN</SelectItem>
                        </SelectContent>
                      </Select>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </TabsContent>

        {/* PAYMENTS TAB */}
        <TabsContent value="payments">
          <div className="overflow-x-auto rounded-lg border border-border bg-card">
            <table className="w-full text-sm">
              <thead>
                <tr className="border-b border-border bg-secondary/60 text-left text-xs uppercase tracking-wider text-muted-foreground">
                  <th className="px-4 py-3 font-medium">Order</th>
                  <th className="px-4 py-3 font-medium">User</th>
                  <th className="px-4 py-3 font-medium">Ref</th>
                  <th className="px-4 py-3 font-medium">Amount</th>
                  <th className="px-4 py-3 font-medium">Date</th>
                  <th className="px-4 py-3 font-medium">Status</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-border/70">
                {payments.map((p) => (
                  <tr key={p.paymentId} className="hover:bg-secondary/35">
                    <td className="px-4 py-3 font-mono text-xs">{p.orderId}</td>
                    <td className="px-4 py-3 text-xs">User #{p.userId}</td>
                    <td className="px-4 py-3 font-mono text-xs text-muted-foreground">
                      {p.transactionReference}
                    </td>
                    <td className="px-4 py-3 font-medium">
                      {formatCurrency(p.amount, p.currency)}
                    </td>
                    <td className="px-4 py-3 text-xs text-muted-foreground">
                      {formatDate(p.createdAt)}
                    </td>
                    <td className="px-4 py-3">
                      <Select
                        value={p.status}
                        onValueChange={(v) =>
                          handlePaymentStatus(p.paymentId, v as PaymentStatus)
                        }
                      >
                        <SelectTrigger className="h-8 w-36 text-xs">
                          <SelectValue />
                        </SelectTrigger>
                        <SelectContent>
                          {PAYMENT_STATUSES.map((st) => (
                            <SelectItem key={st} value={st}>
                              {st}
                            </SelectItem>
                          ))}
                        </SelectContent>
                      </Select>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </TabsContent>

        {/* MAIL CONSOLE TAB */}
        <TabsContent value="mail">
          <Card className="max-w-xl">
            <CardHeader>
              <CardTitle>Mail Dispatch Console</CardTitle>
              <CardDescription>
                Trigger `mail-service` endpoints directly (`/mail/auth/send-otp`,
                `/mail/user/welcome`, `/mail/admin/new-book-notification`).
              </CardDescription>
            </CardHeader>
            <CardContent>
              <form onSubmit={handleSendMail} className="space-y-4">
                <div className="space-y-1.5">
                  <Label>Template</Label>
                  <Select
                    value={mailKind}
                    onValueChange={(v) =>
                      setMailKind(v as "otp" | "welcome" | "new-book")
                    }
                  >
                    <SelectTrigger>
                      <SelectValue />
                    </SelectTrigger>
                    <SelectContent>
                      <SelectItem value="welcome">
                        POST /mail/user/welcome
                      </SelectItem>
                      <SelectItem value="otp">
                        POST /mail/auth/send-otp
                      </SelectItem>
                      <SelectItem value="new-book">
                        POST /mail/admin/new-book-notification
                      </SelectItem>
                    </SelectContent>
                  </Select>
                </div>

                <div className="space-y-1.5">
                  <Label>Recipient Email</Label>
                  <Input
                    type="email"
                    value={mailTo}
                    onChange={(e) => setMailTo(e.target.value)}
                    placeholder="reader@kitabghar.org"
                    required
                  />
                </div>

                {(mailKind === "welcome" || mailKind === "otp") && (
                  <div className="space-y-1.5">
                    <Label>User Name</Label>
                    <Input
                      value={mailUserName}
                      onChange={(e) => setMailUserName(e.target.value)}
                      placeholder="Aarav Sharma"
                      required={mailKind === "welcome"}
                    />
                  </div>
                )}

                {mailKind === "otp" && (
                  <div className="space-y-1.5">
                    <Label>OTP Code</Label>
                    <Input
                      value={mailOtp}
                      onChange={(e) => setMailOtp(e.target.value)}
                      placeholder="123456"
                      className="font-mono"
                      required
                    />
                  </div>
                )}

                {mailKind === "new-book" && (
                  <div className="grid gap-4 sm:grid-cols-2">
                    <div className="space-y-1.5">
                      <Label>Book Title</Label>
                      <Input
                        value={mailBookTitle}
                        onChange={(e) => setMailBookTitle(e.target.value)}
                        required
                      />
                    </div>
                    <div className="space-y-1.5">
                      <Label>Author</Label>
                      <Input
                        value={mailAuthor}
                        onChange={(e) => setMailAuthor(e.target.value)}
                        required
                      />
                    </div>
                    <div className="space-y-1.5">
                      <Label>ISBN</Label>
                      <Input
                        value={mailIsbn}
                        onChange={(e) => setMailIsbn(e.target.value)}
                      />
                    </div>
                    <div className="space-y-1.5">
                      <Label>Price</Label>
                      <Input
                        type="number"
                        step="0.01"
                        value={mailPrice}
                        onChange={(e) => setMailPrice(e.target.value)}
                      />
                    </div>
                  </div>
                )}

                <Button type="submit" disabled={sendingMail}>
                  {sendingMail ? (
                    <Loader2 className="h-4 w-4 animate-spin" />
                  ) : (
                    <Mail className="h-4 w-4" />
                  )}
                  Send Dispatch
                </Button>
              </form>
            </CardContent>
          </Card>
        </TabsContent>
      </Tabs>

      {/* Book Create/Edit Dialog */}
      <Dialog open={bookModalOpen} onOpenChange={setBookModalOpen}>
        <DialogContent className="max-h-[90vh] overflow-y-auto">
          <DialogHeader>
            <DialogTitle>
              {editingBookId ? "Edit Book Edition" : "Add New Book"}
            </DialogTitle>
            <DialogDescription>
              {editingBookId
                ? "Update catalog details for this title."
                : "Adding a book triggers the admin new-book notification email."}
            </DialogDescription>
          </DialogHeader>
          <form onSubmit={handleSaveBook} className="space-y-4">
            <div className="grid gap-4 sm:grid-cols-2">
              <div className="space-y-1.5 sm:col-span-2">
                <Label>Title</Label>
                <Input
                  value={bookForm.title}
                  onChange={(e) =>
                    setBookForm({ ...bookForm, title: e.target.value })
                  }
                  required
                />
              </div>
              <div className="space-y-1.5">
                <Label>Author</Label>
                <Input
                  value={bookForm.author}
                  onChange={(e) =>
                    setBookForm({ ...bookForm, author: e.target.value })
                  }
                  required
                />
              </div>
              <div className="space-y-1.5">
                <Label>ISBN</Label>
                <Input
                  value={bookForm.isbn}
                  onChange={(e) =>
                    setBookForm({ ...bookForm, isbn: e.target.value })
                  }
                  required
                />
              </div>
              <div className="space-y-1.5">
                <Label>Category</Label>
                <Input
                  value={bookForm.category}
                  onChange={(e) =>
                    setBookForm({ ...bookForm, category: e.target.value })
                  }
                  placeholder="Fiction"
                />
              </div>
              <div className="space-y-1.5">
                <Label>Price (INR)</Label>
                <Input
                  type="number"
                  step="0.01"
                  min="1"
                  value={bookForm.price}
                  onChange={(e) =>
                    setBookForm({ ...bookForm, price: Number(e.target.value) })
                  }
                  required
                />
              </div>
              <div className="space-y-1.5">
                <Label>Stock Quantity</Label>
                <Input
                  type="number"
                  min="0"
                  value={bookForm.stockQuantity}
                  onChange={(e) =>
                    setBookForm({
                      ...bookForm,
                      stockQuantity: Number(e.target.value),
                    })
                  }
                  required
                />
              </div>
              <div className="space-y-1.5">
                <Label>Cover Image URL (optional)</Label>
                <Input
                  value={bookForm.coverImageUrl}
                  onChange={(e) =>
                    setBookForm({ ...bookForm, coverImageUrl: e.target.value })
                  }
                  placeholder="https://..."
                />
              </div>
              <div className="space-y-1.5 sm:col-span-2">
                <Label>Description</Label>
                <Textarea
                  value={bookForm.description}
                  onChange={(e) =>
                    setBookForm({ ...bookForm, description: e.target.value })
                  }
                  placeholder="Brief synopsis..."
                />
              </div>
            </div>
            <DialogFooter>
              <Button
                type="button"
                variant="outline"
                onClick={() => setBookModalOpen(false)}
              >
                Cancel
              </Button>
              <Button type="submit" disabled={savingBook}>
                {savingBook && <Loader2 className="h-4 w-4 animate-spin" />}
                {editingBookId ? "Save Changes" : "Create Book"}
              </Button>
            </DialogFooter>
          </form>
        </DialogContent>
      </Dialog>
    </div>
  );
}
